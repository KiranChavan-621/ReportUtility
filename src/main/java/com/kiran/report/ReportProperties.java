package com.kiran.report;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "report")
@Getter @Setter
public class ReportProperties {
    @NotBlank private String outputDir = "./reports";
    @NotBlank private String cron = "0 0 7 * * *";
    @Valid private Email email = new Email();
    @Valid private S3 s3 = new S3();
    @Valid private Sftp sftp = new Sftp();

    @Getter @Setter public static class Email {
        private boolean enabled;
        private String from = "reports@example.com";
        private List<String> recipients = new ArrayList<>();
    }
    @Getter @Setter public static class S3 {
        private boolean enabled;
        private String bucket;
        private String region = "ap-south-1";
        private String prefix = "reports/";
    }
    @Getter @Setter public static class Sftp {
        private boolean enabled;
        private String host;
        private int port = 22;
        private String username;
        private String password;
        private String remoteDir = "/upload";
        private String knownHosts;   // path to known_hosts; strongly recommended
    }
}
