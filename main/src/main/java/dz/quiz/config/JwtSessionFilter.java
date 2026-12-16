package dz.quiz.config;

import dz.quiz.service.JwtSessionService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@Component
public class JwtSessionFilter extends OncePerRequestFilter {
    private static final Logger LOG = LoggerFactory.getLogger(JwtSessionFilter.class);

    private final JwtSessionService jwtSessionService;

    public JwtSessionFilter(JwtSessionService jwtSessionService) {
        this.jwtSessionService = jwtSessionService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                jwtSessionService.verifyAndCreateSession(token);
            } catch (Exception e) {
                LOG.warn("Bearer session verification failed for {} {}: {} ({})",
                        request.getMethod(), request.getRequestURI(), e.getClass().getSimpleName(), e.getMessage());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
