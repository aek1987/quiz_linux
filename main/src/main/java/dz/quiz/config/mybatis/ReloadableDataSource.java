package dz.quiz.config.mybatis;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.jdbc.datasource.AbstractDataSource;

import java.io.Closeable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Reloadable DataSource wrapper around HikariCP that can synchronously drain and close
 * the active SQLite pool (releasing OS file locks) before running a file operation and
 * reconnecting a brand-new pool to the resolved database URL.
 */
public class ReloadableDataSource extends AbstractDataSource implements Closeable, DisposableBean {
    private static final Logger LOG = LoggerFactory.getLogger(ReloadableDataSource.class);
    private static final Duration DRAIN_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration RELOAD_WAIT_TIMEOUT = Duration.ofSeconds(30);
    private static final AtomicInteger POOL_SEQUENCE = new AtomicInteger(0);

    @FunctionalInterface
    public interface CheckedRunnable<E extends Exception> {
        void run() throws E;
    }

    private static final class PoolHandle {
        final HikariDataSource pool;
        final String jdbcUrl;
        final AtomicInteger activeConnections = new AtomicInteger(0);

        PoolHandle(HikariDataSource pool, String jdbcUrl) {
            this.pool = pool;
            this.jdbcUrl = jdbcUrl;
        }
    }

    private final Supplier<String> jdbcUrlSupplier;
    private final Object lifecycleLock = new Object();

    private PoolHandle current;
    private boolean reloading;
    private boolean closed;

    public ReloadableDataSource(Supplier<String> jdbcUrlSupplier) {
        this.jdbcUrlSupplier = jdbcUrlSupplier;
        this.current = openPool();
    }

    @Override
    public Connection getConnection() throws SQLException {
        PoolHandle handle = acquireHandle();
        Connection rawConnection = null;
        try {
            rawConnection = handle.pool.getConnection();
            return wrapConnection(rawConnection, handle);
        } catch (Throwable error) {
            closeRawQuietly(rawConnection, error);
            releaseHandle(handle);
            throw asSqlOrUnchecked(error);
        }
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        PoolHandle handle = acquireHandle();
        Connection rawConnection = null;
        try {
            rawConnection = handle.pool.getConnection(username, password);
            return wrapConnection(rawConnection, handle);
        } catch (Throwable error) {
            closeRawQuietly(rawConnection, error);
            releaseHandle(handle);
            throw asSqlOrUnchecked(error);
        }
    }

    /**
     * Blocks new connection requests, waits briefly for active connections to close,
     * closes the current HikariCP pool completely to release SQLite file locks, runs
     * {@code action}, and always reconnects a fresh pool in a {@code finally} block.
     */
    public <E extends Exception> void executeWhileDisconnected(CheckedRunnable<E> action) throws E, SQLException {
        PoolHandle previous;
        synchronized (lifecycleLock) {
            long waitDeadline = System.nanoTime() + RELOAD_WAIT_TIMEOUT.toNanos();
            while (reloading && !closed) {
                long remaining = waitDeadline - System.nanoTime();
                if (remaining <= 0L) {
                    throw new SQLException("Timed out waiting for an ongoing database reconnect to finish.");
                }
                waitQuietly(remaining);
            }
            if (closed) {
                throw new SQLException("Database connection pool is closed.");
            }
            reloading = true;
            previous = current;

            if (previous != null) {
                long drainDeadline = System.nanoTime() + DRAIN_TIMEOUT.toNanos();
                while (previous.activeConnections.get() > 0 && !closed) {
                    long remaining = drainDeadline - System.nanoTime();
                    if (remaining <= 0L) {
                        LOG.warn("Closing pool {} with {} active connection(s) still open after {}s drain timeout",
                                previous.pool.getPoolName(), previous.activeConnections.get(), DRAIN_TIMEOUT.toSeconds());
                        break;
                    }
                    waitQuietly(remaining);
                }
            }
            current = null;
        }

        // Close outside lifecycleLock so late connection.close() calls never block on shutdown.
        closePoolQuietly(previous);

        Throwable primaryFailure = null;
        try {
            action.run();
        } catch (Throwable failure) {
            primaryFailure = failure;
            throw failure;
        } finally {
            PoolHandle replacement = null;
            Throwable reconnectFailure = null;
            boolean shouldCloseReplacement;
            synchronized (lifecycleLock) {
                shouldCloseReplacement = closed;
            }
            if (!shouldCloseReplacement) {
                try {
                    replacement = openPool();
                } catch (Throwable failure) {
                    reconnectFailure = failure;
                    LOG.error("Failed to reconnect SQLite connection pool after release", failure);
                }
            }

            boolean discardReplacement = false;
            synchronized (lifecycleLock) {
                if (closed) {
                    discardReplacement = true;
                    current = null;
                } else {
                    current = replacement;
                }
                reloading = false;
                lifecycleLock.notifyAll();
            }

            if (discardReplacement) {
                closePoolQuietly(replacement);
            }

            if (reconnectFailure != null) {
                if (primaryFailure != null) {
                    primaryFailure.addSuppressed(reconnectFailure);
                } else {
                    throw asSqlOrUnchecked(reconnectFailure);
                }
            }
        }
    }

    public void reconnect() throws SQLException {
        this.<RuntimeException>executeWhileDisconnected(() -> {});
    }

    public String getCurrentJdbcUrl() {
        synchronized (lifecycleLock) {
            return current != null ? current.jdbcUrl : null;
        }
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface.isInstance(this)) {
            return iface.cast(this);
        }
        PoolHandle handle;
        synchronized (lifecycleLock) {
            handle = current;
        }
        if (handle != null) {
            return handle.pool.unwrap(iface);
        }
        throw new SQLException("DataSource of type [" + getClass().getName()
                + "] cannot be unwrapped as [" + iface.getName() + "]");
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        if (iface.isInstance(this)) {
            return true;
        }
        PoolHandle handle;
        synchronized (lifecycleLock) {
            handle = current;
        }
        return handle != null && handle.pool.isWrapperFor(iface);
    }

    @Override
    public void destroy() {
        close();
    }

    @Override
    public void close() {
        PoolHandle toClose;
        synchronized (lifecycleLock) {
            if (closed) {
                return;
            }
            closed = true;
            toClose = current;
            current = null;
            lifecycleLock.notifyAll();
        }
        closePoolQuietly(toClose);
    }

    private PoolHandle openPool() {
        String jdbcUrl = jdbcUrlSupplier.get();
        HikariConfig config = new HikariConfig();
        config.setPoolName("learnspace-sqlite-pool-" + POOL_SEQUENCE.incrementAndGet());
        config.setDriverClassName("org.sqlite.JDBC");
        config.setJdbcUrl(jdbcUrl);
        HikariDataSource pool = new HikariDataSource(config);
        LOG.info("Opened SQLite pool {} for {}", pool.getPoolName(), jdbcUrl);
        return new PoolHandle(pool, jdbcUrl);
    }

    private void closePoolQuietly(PoolHandle handle) {
        if (handle == null) {
            return;
        }
        String poolName = handle.pool.getPoolName();
        LOG.info("Closing SQLite pool {} to release lock on {}", poolName, handle.jdbcUrl);
        try {
            handle.pool.close();
            LOG.info("Closed SQLite pool {}", poolName);
        } catch (RuntimeException error) {
            LOG.warn("Error while closing SQLite pool {}", poolName, error);
        }
    }

    private PoolHandle acquireHandle() throws SQLException {
        long deadlineNanos = System.nanoTime() + RELOAD_WAIT_TIMEOUT.toNanos();
        synchronized (lifecycleLock) {
            while (reloading && !closed) {
                long remaining = deadlineNanos - System.nanoTime();
                if (remaining <= 0L) {
                    throw new SQLException("Timed out waiting for SQLite database reconnect.");
                }
                waitQuietly(remaining);
            }
            if (closed || current == null) {
                throw new SQLException("Database connection pool is closed.");
            }
            current.activeConnections.incrementAndGet();
            return current;
        }
    }

    private void releaseHandle(PoolHandle handle) {
        synchronized (lifecycleLock) {
            if (handle.activeConnections.decrementAndGet() <= 0) {
                lifecycleLock.notifyAll();
            }
        }
    }

    private Connection wrapConnection(Connection delegate, PoolHandle handle) {
        AtomicBoolean connectionClosed = new AtomicBoolean(false);
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("close".equals(name) && method.getParameterCount() == 0) {
                        if (connectionClosed.compareAndSet(false, true)) {
                            try {
                                return method.invoke(delegate, args);
                            } catch (InvocationTargetException e) {
                                throw e.getCause();
                            } finally {
                                releaseHandle(handle);
                            }
                        }
                        return null;
                    }
                    if ("isClosed".equals(name) && method.getParameterCount() == 0 && connectionClosed.get()) {
                        return true;
                    }
                    if ("equals".equals(name) && method.getParameterCount() == 1) {
                        return proxy == args[0];
                    }
                    if ("hashCode".equals(name) && method.getParameterCount() == 0) {
                        return System.identityHashCode(proxy);
                    }
                    if ("toString".equals(name) && method.getParameterCount() == 0) {
                        return "ReloadableConnection(" + delegate + ")";
                    }
                    try {
                        return method.invoke(delegate, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                }
        );
    }

    private void waitQuietly(long remainingNanos) throws SQLException {
        long millis = remainingNanos / 1_000_000L;
        int nanos = (int) (remainingNanos % 1_000_000L);
        try {
            lifecycleLock.wait(millis, nanos);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new SQLException("Interrupted while waiting for SQLite database reconnect.", interrupted);
        }
    }

    private void closeRawQuietly(Connection rawConnection, Throwable primary) {
        if (rawConnection == null) {
            return;
        }
        try {
            rawConnection.close();
        } catch (SQLException suppressed) {
            primary.addSuppressed(suppressed);
        }
    }

    private SQLException asSqlOrUnchecked(Throwable error) {
        if (error instanceof SQLException sqlException) {
            return sqlException;
        }
        if (error instanceof RuntimeException runtimeException) {
            throw runtimeException;
        }
        if (error instanceof Error err) {
            throw err;
        }
        return new SQLException("Could not acquire database connection.", error);
    }
}
