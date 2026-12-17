package com.kiran.report;

import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.ServerSideEncryption;

@Service
public class S3Uploader {
    private static final Logger log = LoggerFactory.getLogger(S3Uploader.class);
    private final ReportProperties props;
    public S3Uploader(ReportProperties props) { this.props = props; }

    /** Credentials come from the AWS default chain (env vars, ~/.aws, or IAM role), never from code. */
    public void upload(Path... files) {
        ReportProperties.S3 s3 = props.getS3();
        if (s3.getBucket() == null || s3.getBucket().isBlank()) throw new ReportException("report.s3.bucket is not set");
        try (S3Client client = S3Client.builder().region(Region.of(s3.getRegion())).build()) {
            for (Path file : files) {
                String key = s3.getPrefix() + file.getFileName();
                client.putObject(PutObjectRequest.builder().bucket(s3.getBucket()).key(key)
                        .serverSideEncryption(ServerSideEncryption.AES256).build(), RequestBody.fromFile(file));
                log.info("Uploaded {} to s3://{}/{}", file.getFileName(), s3.getBucket(), key);
            }
        }
    }
}
