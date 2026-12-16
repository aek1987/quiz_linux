-- Linux System Administration: 100 questions for each difficulty level.
CREATE TEMP TABLE _linux_quiz_base (
  difficulty TEXT NOT NULL DEFAULT 'BEGINNER',
  category TEXT NOT NULL,
  seq INTEGER NOT NULL,
  task TEXT NOT NULL,
  answer TEXT NOT NULL,
  PRIMARY KEY(difficulty, category, seq)
);
INSERT INTO _linux_quiz_base(category,seq,task,answer) VALUES
('files',1,'print the current working directory','pwd'),
('files',2,'list files and folders','ls'),
('files',3,'change to another directory','cd'),
('files',4,'create a new directory','mkdir'),
('files',5,'create an empty file or refresh its timestamp','touch'),
('files',6,'copy a file to another path','cp'),
('files',7,'move or rename a file','mv'),
('files',8,'remove a file','rm'),
('files',9,'remove an empty directory','rmdir'),
('files',10,'display directories as a tree','tree'),
('text',1,'display a text file in the terminal','cat'),
('text',2,'read a long file one screen at a time','less'),
('text',3,'show the first lines of a file','head'),
('text',4,'show the last lines of a file','tail'),
('text',5,'search text for matching lines','grep'),
('text',6,'search directory trees by file name or criteria','find'),
('text',7,'search the indexed file-name database','locate'),
('text',8,'count lines words and bytes','wc'),
('text',9,'sort lines alphabetically or numerically','sort'),
('text',10,'remove adjacent duplicate lines','uniq'),
('accounts',1,'show the current login name','whoami'),
('accounts',2,'show a user numeric IDs and groups','id'),
('accounts',3,'list a user group memberships','groups'),
('accounts',4,'change file permission bits','chmod'),
('accounts',5,'change file owner','chown'),
('accounts',6,'change a file group owner','chgrp'),
('accounts',7,'set the default permission mask','umask'),
('accounts',8,'change a user password','passwd'),
('accounts',9,'create a local user account','useradd'),
('accounts',10,'create a local group','groupadd'),
('processes',1,'show a snapshot of running processes','ps'),
('processes',2,'view processes interactively with resource use','top'),
('processes',3,'find process IDs by process name','pgrep'),
('processes',4,'send a signal to a process ID','kill'),
('processes',5,'send a signal to processes by name','pkill'),
('processes',6,'start a process with an adjusted priority','nice'),
('processes',7,'change the priority of a running process','renice'),
('processes',8,'list jobs in the current shell','jobs'),
('processes',9,'resume a shell job in the background','bg'),
('processes',10,'bring a shell job to the foreground','fg'),
('storage',1,'show free space on mounted filesystems','df'),
('storage',2,'show space used by directories and files','du'),
('storage',3,'list block devices','lsblk'),
('storage',4,'show filesystem type and UUID for a device','blkid'),
('storage',5,'attach a filesystem to the directory tree','mount'),
('storage',6,'detach a mounted filesystem','umount'),
('storage',7,'create or inspect a tar archive','tar'),
('storage',8,'compress a file using gzip','gzip'),
('storage',9,'decompress a gzip file','gunzip'),
('storage',10,'extract files from a ZIP archive','unzip'),
('network',1,'view and configure IP addresses and links','ip'),
('network',2,'test whether a host responds to ICMP echo','ping'),
('network',3,'show listening and active sockets','ss'),
('network',4,'transfer data from or to a URL','curl'),
('network',5,'download files from the web','wget'),
('network',6,'open a secure remote shell','ssh'),
('network',7,'copy files over SSH','scp'),
('network',8,'print the system host name','hostname'),
('network',9,'query hosts and services through system databases','getent'),
('network',10,'inspect DNS resolver status','resolvectl'),
('packages',1,'refresh package indexes on Debian-family systems','apt update'),
('packages',2,'install a package on Debian-family systems','apt install'),
('packages',3,'query installed Debian packages','dpkg -l'),
('packages',4,'install packages on Fedora-family systems','dnf install'),
('packages',5,'query or install RPM packages','rpm'),
('packages',6,'install packages on openSUSE','zypper install'),
('packages',7,'install packages on Arch Linux','pacman -S'),
('packages',8,'install a snap package','snap install'),
('packages',9,'install a Flatpak application','flatpak install'),
('packages',10,'remove a package with APT','apt remove'),
('services',1,'check a service systemd status','systemctl status'),
('services',2,'read the systemd journal','journalctl'),
('services',3,'read kernel ring-buffer messages','dmesg'),
('services',4,'write a message to the system log','logger'),
('services',5,'rotate and manage log files','logrotate'),
('services',6,'show how long the system has been running','uptime'),
('services',7,'restart the computer','reboot'),
('services',8,'shut down the computer','shutdown'),
('services',9,'analyze systemd boot performance','systemd-analyze'),
('services',10,'manage a service with the compatibility command','service'),
('shell',1,'print text to standard output','echo'),
('shell',2,'print formatted output','printf'),
('shell',3,'display environment variables','env'),
('shell',4,'set or export a shell environment variable','export'),
('shell',5,'run a script in the current shell','source'),
('shell',6,'create a shell command shortcut','alias'),
('shell',7,'view commands saved in shell history','history'),
('shell',8,'read a command manual page','man'),
('shell',9,'locate an executable through PATH','which'),
('shell',10,'identify how the shell resolves a command','type'),
('system',1,'display kernel and machine information','uname'),
('system',2,'show the current date and time','date'),
('system',3,'view or configure time and timezone settings','timedatectl'),
('system',4,'display a text calendar','cal'),
('system',5,'edit a user recurring cron schedule','crontab'),
('system',6,'schedule a one-time command','at'),
('system',7,'list users currently logged in','who'),
('system',8,'show logged-in users and their activity','w'),
('system',9,'view previous login records','last'),
('system',10,'view or change the system host configuration','hostnamectl');

INSERT INTO _linux_quiz_base(difficulty,category,seq,task,answer) VALUES
('INTERMEDIATE','files',1,'synchronize directory trees efficiently','rsync'),('INTERMEDIATE','files',2,'copy files while setting permissions and ownership','install'),('INTERMEDIATE','files',3,'display detailed file metadata','stat'),('INTERMEDIATE','files',4,'identify a file content type','file'),('INTERMEDIATE','files',5,'run a command for each matching path','find -exec'),('INTERMEDIATE','files',6,'turn standard input items into command arguments','xargs'),('INTERMEDIATE','files',7,'create a hard link or symbolic link','ln'),('INTERMEDIATE','files',8,'read a symbolic link target','readlink'),('INTERMEDIATE','files',9,'print a canonical absolute path','realpath'),('INTERMEDIATE','files',10,'set a file exact size','truncate'),
('INTERMEDIATE','text',1,'edit text streams using addressed substitutions','sed'),('INTERMEDIATE','text',2,'process text by fields and patterns','awk'),('INTERMEDIATE','text',3,'extract selected columns from delimited lines','cut'),('INTERMEDIATE','text',4,'merge corresponding lines from files','paste'),('INTERMEDIATE','text',5,'translate or delete characters in a stream','tr'),('INTERMEDIATE','text',6,'copy output to a file and continue a pipeline','tee'),('INTERMEDIATE','text',7,'compare two files line by line','diff'),('INTERMEDIATE','text',8,'apply a unified diff to source files','patch'),('INTERMEDIATE','text',9,'query and transform JSON from the command line','jq'),('INTERMEDIATE','text',10,'convert text between character encodings','iconv'),
('INTERMEDIATE','accounts',1,'modify a local user account','usermod'),('INTERMEDIATE','accounts',2,'modify a local group definition','groupmod'),('INTERMEDIATE','accounts',3,'manage group membership and passwords','gpasswd'),('INTERMEDIATE','accounts',4,'configure password aging and expiry','chage'),('INTERMEDIATE','accounts',5,'read filesystem access-control lists','getfacl'),('INTERMEDIATE','accounts',6,'set filesystem access-control entries','setfacl'),('INTERMEDIATE','accounts',7,'edit sudo policy with syntax checking','visudo'),('INTERMEDIATE','accounts',8,'list commands allowed through sudo','sudo -l'),('INTERMEDIATE','accounts',9,'inspect failed-login lockout records','faillock'),('INTERMEDIATE','accounts',10,'start a shell with a different effective group','newgrp'),
('INTERMEDIATE','processes',1,'display process ancestry as a tree','pstree'),('INTERMEDIATE','processes',2,'report per-process CPU and resource statistics','pidstat'),('INTERMEDIATE','processes',3,'report CPU and device I/O statistics','iostat'),('INTERMEDIATE','processes',4,'report memory and system activity snapshots','vmstat'),('INTERMEDIATE','processes',5,'report collected system activity history','sar'),('INTERMEDIATE','processes',6,'trace a process system calls','strace'),('INTERMEDIATE','processes',7,'list processes that have files open','lsof'),('INTERMEDIATE','processes',8,'find processes using a file or socket','fuser'),('INTERMEDIATE','processes',9,'monitor systemd control-group resource use','systemd-cgtop'),('INTERMEDIATE','processes',10,'inspect or change process resource limits','prlimit'),
('INTERMEDIATE','storage',1,'list physical volumes used by LVM','pvs'),('INTERMEDIATE','storage',2,'list LVM volume groups','vgs'),('INTERMEDIATE','storage',3,'list LVM logical volumes','lvs'),('INTERMEDIATE','storage',4,'create an LVM logical volume','lvcreate'),('INTERMEDIATE','storage',5,'extend an LVM logical volume','lvextend'),('INTERMEDIATE','storage',6,'grow an ext filesystem','resize2fs'),('INTERMEDIATE','storage',7,'grow an XFS filesystem','xfs_growfs'),('INTERMEDIATE','storage',8,'show mounted filesystems and mount sources','findmnt'),('INTERMEDIATE','storage',9,'inspect disk health through SMART','smartctl'),('INTERMEDIATE','storage',10,'create or edit a disk partition table','parted'),
('INTERMEDIATE','network',1,'inspect or change the kernel route table','ip route'),('INTERMEDIATE','network',2,'inspect the neighbor or ARP table','ip neigh'),('INTERMEDIATE','network',3,'capture packets on a network interface','tcpdump'),('INTERMEDIATE','network',4,'trace the network path to a destination','traceroute'),('INTERMEDIATE','network',5,'measure route latency and packet loss interactively','mtr'),('INTERMEDIATE','network',6,'query DNS records','dig'),('INTERMEDIATE','network',7,'manage NetworkManager connections','nmcli'),('INTERMEDIATE','network',8,'inspect or configure Ethernet device settings','ethtool'),('INTERMEDIATE','network',9,'inspect or manage nftables firewall rules','nft'),('INTERMEDIATE','network',10,'display network protocol statistics','nstat'),
('INTERMEDIATE','services',1,'print a unit systemd definition','systemctl cat'),('INTERMEDIATE','services',2,'inspect properties of a systemd unit','systemctl show'),('INTERMEDIATE','services',3,'reload systemd unit files after changes','systemctl daemon-reload'),('INTERMEDIATE','services',4,'filter journal records for a specific unit','journalctl -u'),('INTERMEDIATE','services',5,'filter journal records by time','journalctl --since'),('INTERMEDIATE','services',6,'list systemd timer units','systemctl list-timers'),('INTERMEDIATE','services',7,'list dependencies for a systemd unit','systemctl list-dependencies'),('INTERMEDIATE','services',8,'run a transient service through systemd','systemd-run'),('INTERMEDIATE','services',9,'inspect the boot critical chain','systemd-analyze critical-chain'),('INTERMEDIATE','services',10,'validate a logrotate configuration without changing logs','logrotate -d'),
('INTERMEDIATE','shell',1,'fail a pipeline when any command fails','set -o pipefail'),('INTERMEDIATE','shell',2,'run cleanup code when a shell receives a signal','trap'),('INTERMEDIATE','shell',3,'parse short options in a shell script','getopts'),('INTERMEDIATE','shell',4,'read input into shell variables','read'),('INTERMEDIATE','shell',5,'create a private temporary file or directory','mktemp'),('INTERMEDIATE','shell',6,'lock a file or command against concurrent runs','flock'),('INTERMEDIATE','shell',7,'stop a command after a time limit','timeout'),('INTERMEDIATE','shell',8,'keep a command running after terminal logout','nohup'),('INTERMEDIATE','shell',9,'start a command in a new session','setsid'),('INTERMEDIATE','shell',10,'set shell resource limits','ulimit'),
('INTERMEDIATE','system',1,'inspect the time synchronization service','chronyc'),('INTERMEDIATE','system',2,'query NTP peers and associations','ntpq'),('INTERMEDIATE','system',3,'inspect time synchronization status','timedatectl timesync-status'),('INTERMEDIATE','system',4,'show jobs queued with the at scheduler','atq'),('INTERMEDIATE','system',5,'run executable scripts in a directory','run-parts'),('INTERMEDIATE','system',6,'inspect recent login records per account','lastlog'),('INTERMEDIATE','system',7,'inspect system identity and chassis details','hostnamectl status'),('INTERMEDIATE','system',8,'query package metadata on Debian systems','apt-cache'),('INTERMEDIATE','system',9,'hold a package at its current version','apt-mark hold'),('INTERMEDIATE','system',10,'verify installed files against RPM package metadata','rpm -V'),
('INTERMEDIATE','packages',1,'query files installed by a Debian package','dpkg-query -L'),('INTERMEDIATE','packages',2,'reconfigure an installed Debian package','dpkg-reconfigure'),('INTERMEDIATE','packages',3,'repair missing dependencies with APT','apt-get -f install'),('INTERMEDIATE','packages',4,'review package transaction history with DNF','dnf history'),('INTERMEDIATE','packages',5,'search DNF repositories for package metadata','dnf repoquery'),('INTERMEDIATE','packages',6,'list files belonging to an RPM package','rpm -ql'),('INTERMEDIATE','packages',7,'list installed RPM package names','rpm -qa'),('INTERMEDIATE','packages',8,'find which Debian package owns a file','dpkg -S'),('INTERMEDIATE','packages',9,'show package installation status and version','dpkg-query -W'),('INTERMEDIATE','packages',10,'inspect enabled DNF repositories','dnf repolist');

INSERT INTO _linux_quiz_base(difficulty,category,seq,task,answer) VALUES
('ADVANCED','kernel',1,'read or change runtime kernel parameters','sysctl'),('ADVANCED','kernel',2,'load a kernel module and its dependencies','modprobe'),('ADVANCED','kernel',3,'inspect metadata for a kernel module','modinfo'),('ADVANCED','kernel',4,'list currently loaded kernel modules','lsmod'),('ADVANCED','kernel',5,'collect performance counters and call stacks','perf'),('ADVANCED','kernel',6,'trace kernel and user-space events with eBPF','bpftrace'),('ADVANCED','kernel',7,'record and inspect kernel tracing events','trace-cmd'),('ADVANCED','kernel',8,'inspect NUMA memory statistics','numastat'),('ADVANCED','kernel',9,'bind a process to NUMA nodes or CPUs','numactl'),('ADVANCED','kernel',10,'apply a system performance tuning profile','tuned-adm'),
('ADVANCED','security',1,'configure Linux audit rules','auditctl'),('ADVANCED','security',2,'search Linux audit records','ausearch'),('ADVANCED','security',3,'summarize Linux audit logs','aureport'),('ADVANCED','security',4,'manage SELinux policy mappings and ports','semanage'),('ADVANCED','security',5,'restore SELinux file labels from policy','restorecon'),('ADVANCED','security',6,'inspect SELinux enforcement state','getenforce'),('ADVANCED','security',7,'temporarily change SELinux enforcement mode','setenforce'),('ADVANCED','security',8,'inspect AppArmor profile status','aa-status'),('ADVANCED','security',9,'load or replace AppArmor profiles','apparmor_parser'),('ADVANCED','security',10,'inspect and clear PAM login failure tallies','faillock'),
('ADVANCED','storage',1,'repair an XFS filesystem offline','xfs_repair'),('ADVANCED','storage',2,'inspect low-level XFS filesystem metadata','xfs_db'),('ADVANCED','storage',3,'manage Btrfs filesystems and subvolumes','btrfs'),('ADVANCED','storage',4,'scrub a Btrfs filesystem for checksum errors','btrfs scrub'),('ADVANCED','storage',5,'manage ZFS pools and datasets','zpool'),('ADVANCED','storage',6,'manage ZFS filesystems and snapshots','zfs'),('ADVANCED','storage',7,'manage Linux software RAID arrays','mdadm'),('ADVANCED','storage',8,'configure device-mapper multipath','multipath'),('ADVANCED','storage',9,'manage encrypted block devices and LUKS volumes','cryptsetup'),('ADVANCED','storage',10,'resize a physical volume after expanding its device','pvresize'),
('ADVANCED','network',1,'configure traffic control and queueing disciplines','tc'),('ADVANCED','network',2,'create or manage isolated network namespaces','ip netns'),('ADVANCED','network',3,'inspect connection-tracking state','conntrack'),('ADVANCED','network',4,'inspect the active nftables firewall ruleset','nft list ruleset'),('ADVANCED','network',5,'save legacy iptables rules','iptables-save'),('ADVANCED','network',6,'configure policy-routing rules','ip rule'),('ADVANCED','network',7,'inspect or configure IPsec transformations','ip xfrm'),('ADVANCED','network',8,'inspect interface offload and link parameters','ethtool'),('ADVANCED','network',9,'scan TCP services on an authorized host','nmap'),('ADVANCED','network',10,'manage address sets for firewall rules','ipset'),
('ADVANCED','boot',1,'build an initramfs image on Fedora-family systems','dracut'),('ADVANCED','boot',2,'build an initramfs image on Debian-family systems','update-initramfs'),('ADVANCED','boot',3,'manage kernel boot entries on supported systems','grubby'),('ADVANCED','boot',4,'generate a GRUB configuration file','grub-mkconfig'),('ADVANCED','boot',5,'analyze systemd startup time and unit critical paths','systemd-analyze'),('ADVANCED','boot',6,'inspect and manage systemd-boot entries','bootctl'),('ADVANCED','boot',7,'inspect saved process core dumps','coredumpctl'),('ADVANCED','boot',8,'verify the integrity of the systemd journal','journalctl --verify'),('ADVANCED','boot',9,'switch to a systemd rescue target','systemctl rescue'),('ADVANCED','boot',10,'switch the system to a selected systemd target','systemctl isolate'),
('ADVANCED','resources',1,'inspect Linux pressure-stall information','cat /proc/pressure'),('ADVANCED','resources',2,'monitor systemd-managed cgroup resource use','systemd-cgtop'),('ADVANCED','resources',3,'inspect out-of-memory daemon state','oomctl'),('ADVANCED','resources',4,'set CPU scheduling policy and priority','chrt'),('ADVANCED','resources',5,'set CPU affinity for a process','taskset'),('ADVANCED','resources',6,'inspect memory mappings for a process','pmap'),('ADVANCED','resources',7,'inspect kernel slab allocator usage','slabtop'),('ADVANCED','resources',8,'inspect per-process proportional memory use','smem'),('ADVANCED','resources',9,'inspect or change process resource limits','prlimit'),('ADVANCED','resources',10,'record CPU stack samples for performance analysis','perf record'),
('ADVANCED','containers',1,'manage rootless containers and images','podman'),('ADVANCED','containers',2,'build OCI container images','buildah'),('ADVANCED','containers',3,'copy container images between registries','skopeo'),('ADVANCED','containers',4,'run a command in another process namespace','nsenter'),('ADVANCED','containers',5,'create new namespaces for a command','unshare'),('ADVANCED','containers',6,'run a lightweight system container','systemd-nspawn'),('ADVANCED','containers',7,'change the apparent root directory for a command','chroot'),('ADVANCED','containers',8,'manage image-based Linux deployments','rpm-ostree'),('ADVANCED','containers',9,'manage OSTree commits and deployments','ostree'),('ADVANCED','containers',10,'inspect containerd containers and tasks','ctr'),
('ADVANCED','diagnostics',1,'trace library calls made by a process','ltrace'),('ADVANCED','diagnostics',2,'list open files and owning processes','lsof'),('ADVANCED','diagnostics',3,'identify processes using a mount point','fuser'),('ADVANCED','diagnostics',4,'collect a support bundle on supported distributions','sos report'),('ADVANCED','diagnostics',5,'configure and inspect kernel crash dump capture','kdumpctl'),('ADVANCED','diagnostics',6,'analyze a kernel crash dump','crash'),('ADVANCED','diagnostics',7,'inspect application crash reports on supported systems','abrt-cli'),('ADVANCED','diagnostics',8,'trace a process system calls with timing','strace'),('ADVANCED','diagnostics',9,'show systemd boot critical-path details','systemd-analyze critical-chain'),('ADVANCED','diagnostics',10,'inspect and export a process core dump','coredumpctl'),
('ADVANCED','performance',1,'measure command performance counters','perf stat'),('ADVANCED','performance',2,'record CPU profiles for later analysis','perf record'),('ADVANCED','performance',3,'report per-device extended I/O metrics','iostat -x'),('ADVANCED','performance',4,'report historical CPU and device metrics','sar'),('ADVANCED','performance',5,'inspect virtual-memory and run-queue behavior','vmstat'),('ADVANCED','performance',6,'inspect process memory maps and residency','pmap'),('ADVANCED','performance',7,'inspect NUMA node memory use','numastat'),('ADVANCED','performance',8,'trace kernel performance events using eBPF','bpftrace'),('ADVANCED','performance',9,'inspect CPU, memory, and I/O pressure','cat /proc/pressure'),('ADVANCED','performance',10,'inspect per-process CPU scheduling statistics','pidstat'),
('ADVANCED','recovery',1,'check and repair ext filesystem metadata','e2fsck'),('ADVANCED','recovery',2,'inspect and tune ext filesystem parameters','tune2fs'),('ADVANCED','recovery',3,'check a filesystem for errors','fsck'),('ADVANCED','recovery',4,'grow an ext4 filesystem after expanding its volume','resize2fs'),('ADVANCED','recovery',5,'grow an XFS filesystem after expanding its volume','xfs_growfs'),('ADVANCED','recovery',6,'convert an LVM logical volume between layouts','lvconvert'),('ADVANCED','recovery',7,'extend a logical volume using available extents','lvextend'),('ADVANCED','recovery',8,'resize an LVM physical volume after storage expansion','pvresize'),('ADVANCED','recovery',9,'back up LVM volume-group metadata','vgcfgbackup'),('ADVANCED','recovery',10,'change LVM logical-volume activation state','lvchange');

INSERT INTO quiz_courses(title,description,category,published)
SELECT 'Linux System Administration','Linux fundamentals and administration questions across three difficulty levels.','Linux',1
WHERE NOT EXISTS(SELECT 1 FROM quiz_courses WHERE title='Linux System Administration');
CREATE TEMP TABLE _linux_quiz_course(id INTEGER NOT NULL);
INSERT INTO _linux_quiz_course SELECT id FROM quiz_courses WHERE title='Linux System Administration' ORDER BY id DESC LIMIT 1;
CREATE TEMP TABLE _linux_quiz_seed AS
SELECT b.difficulty,b.category,b.seq,b.task,b.answer,
 CASE b.difficulty
  WHEN 'BEGINNER' THEN 'Which Linux command would you use to '||b.task||'?'
  WHEN 'INTERMEDIATE' THEN 'During Linux administration, which command is appropriate to '||b.task||'?'
  ELSE 'When troubleshooting a Linux system, which command would you choose to '||b.task||'?'
 END AS prompt
FROM _linux_quiz_base b;

INSERT INTO quiz_questions(course_id,difficulty,prompt,explanation)
SELECT (SELECT id FROM _linux_quiz_course),s.difficulty,s.prompt,'Use '||s.answer||' to '||s.task||'.'
FROM _linux_quiz_seed s
WHERE NOT EXISTS(SELECT 1 FROM quiz_questions q WHERE q.course_id=(SELECT id FROM _linux_quiz_course) AND q.difficulty=s.difficulty AND q.prompt=s.prompt);
CREATE TEMP TABLE _linux_quiz_missing_answers AS
SELECT q.id AS question_id,s.difficulty,s.category,s.seq,s.task,s.answer
FROM quiz_questions q JOIN _linux_quiz_seed s ON s.difficulty=q.difficulty AND s.prompt=q.prompt
WHERE q.course_id=(SELECT id FROM _linux_quiz_course)
  AND NOT EXISTS(SELECT 1 FROM quiz_answers a WHERE a.question_id=q.id);
INSERT INTO quiz_answers(question_id,answer_text,is_correct,position)
SELECT question_id,answer,1,0 FROM _linux_quiz_missing_answers;
INSERT INTO quiz_answers(question_id,answer_text,is_correct,position)
SELECT m.question_id,d.answer,0,1 FROM _linux_quiz_missing_answers m
JOIN _linux_quiz_seed d ON d.difficulty=m.difficulty AND d.category=m.category AND d.seq=CASE WHEN m.seq=10 THEN 1 ELSE m.seq+1 END;
INSERT INTO quiz_answers(question_id,answer_text,is_correct,position)
SELECT m.question_id,d.answer,0,2 FROM _linux_quiz_missing_answers m
JOIN _linux_quiz_seed d ON d.difficulty=m.difficulty AND d.category=m.category AND d.seq=CASE WHEN m.seq>8 THEN m.seq-8 ELSE m.seq+2 END;
INSERT INTO quiz_answers(question_id,answer_text,is_correct,position)
SELECT m.question_id,d.answer,0,3 FROM _linux_quiz_missing_answers m
JOIN _linux_quiz_seed d ON d.difficulty=m.difficulty AND d.category=m.category AND d.seq=CASE WHEN m.seq>7 THEN m.seq-7 ELSE m.seq+3 END;
DROP TABLE _linux_quiz_missing_answers;
DROP TABLE _linux_quiz_seed;
DROP TABLE _linux_quiz_course;
DROP TABLE _linux_quiz_base;
