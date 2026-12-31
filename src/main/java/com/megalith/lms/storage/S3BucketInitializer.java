package com.megalith.lms.storage;

import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;

/**
 * Creates the application storage bucket at startup, if it does not exist.
 * Infrastructure plumbing only — no business logic here.
 */
@ApplicationScoped
public class S3BucketInitializer {

    @ConfigProperty(name = "app.storage.bucket", defaultValue = "megalith-lms-dev")
    String bucket;

    @Inject
    S3Client s3;

    void onStart(@Observes StartupEvent ev) {
        try {
            s3.headBucket(HeadBucketRequest.builder().bucket(bucket).build());
        } catch (NoSuchBucketException e) {
            s3.createBucket(CreateBucketRequest.builder().bucket(bucket).build());
            Log.infof("Created storage bucket '%s'", bucket);
        }
    }
}
