package com.kiran.report;

import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SftpUploader {
    private static final Logger log = LoggerFactory.getLogger(SftpUploader.class);
    private final ReportProperties props;
    public SftpUploader(ReportProperties props) { this.props = props; }

    public void upload(Path... files) throws Exception {
        ReportProperties.Sftp c = props.getSftp();
        if (c.getHost() == null || c.getHost().isBlank() || c.getUsername() == null) {
            throw new ReportException("report.sftp.host / username are not set");
        }
        JSch jsch = new JSch();
        Session session = null;
        ChannelSftp channel = null;
        try {
            boolean verify = c.getKnownHosts() != null && !c.getKnownHosts().isBlank();
            if (verify) jsch.setKnownHosts(c.getKnownHosts());
            session = jsch.getSession(c.getUsername(), c.getHost(), c.getPort());
            session.setPassword(c.getPassword());
            if (!verify) {
                log.warn("report.sftp.known-hosts not set: host key is NOT verified. Set it in production.");
                session.setConfig("StrictHostKeyChecking", "no");
            }
            session.connect(10_000);
            channel = (ChannelSftp) session.openChannel("sftp");
            channel.connect(10_000);
            for (Path file : files) {
                channel.put(file.toString(), c.getRemoteDir() + "/" + file.getFileName());
                log.info("Uploaded {} to sftp://{}{}", file.getFileName(), c.getHost(), c.getRemoteDir());
            }
        } finally {
            if (channel != null) channel.disconnect();
            if (session != null) session.disconnect();
        }
    }
}
