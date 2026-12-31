package com.megalith.lms.health;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;

/** Readiness check: proves the S3 endpoint, credentials, and the storage bucket are usable. */
@Readiness
@ApplicationScoped
public class RustfsHealthCheck implements HealthCheck {

    @Inject
    S3Client s3;

    @ConfigProperty(name = "app.storage.bucket", defaultValue = "megalith-lms-dev")
    String bucket;

    @Override
    public HealthCheckResponse call() {
        try {
            s3.headBucket(HeadBucketRequest.builder().bucket(bucket).build());
            return HealthCheckResponse.named("rustfs-s3").up().build();
        } catch (Exception e) {
            return HealthCheckResponse.named("rustfs-s3").down().withData("error", String.valueOf(e.getMessage())).build();
        }
    }
}
