package com.megalith.lms;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.BucketAlreadyExistsException;
import software.amazon.awssdk.services.s3.model.BucketAlreadyOwnedByYouException;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Infrastructure connectivity check for the S3 file storage (plan Phase 3).
 * Uses a pinned RustFS container — RustFS speaks the S3 API and replaces MinIO.
 */
@QuarkusTestResource(RustfsTestResource.class)
@QuarkusTest
class RustfsS3ConnectionTest {

    static final String BUCKET = "phase3-roundtrip";

    @Inject
    S3Client s3;

    @Test
    void putGetDeleteRoundTrip() {
        String key = "essay/attempt-1.txt";
        String content = "rustfs-roundtrip-" + System.currentTimeMillis();

        try {
            s3.createBucket(CreateBucketRequest.builder().bucket(BUCKET).build());
        } catch (BucketAlreadyExistsException | BucketAlreadyOwnedByYouException e) {
            // Bucket exists from an earlier run in this container. Not a problem.
        }

        s3.putObject(b -> b.bucket(BUCKET).key(key), RequestBody.fromString(content));
        String stored = s3.getObjectAsBytes(b -> b.bucket(BUCKET).key(key)).asUtf8String();
        assertEquals(content, stored);

        s3.deleteObject(b -> b.bucket(BUCKET).key(key));
        assertTrue(s3.listObjectsV2(b -> b.bucket(BUCKET)).contents().isEmpty());
    }
}
