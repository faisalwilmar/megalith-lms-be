package com.megalith.lms;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

import java.util.Map;

/**
 * Starts a pinned RustFS container for the test profile and injects the S3 client config.
 * RustFS speaks the S3 API and replaces MinIO (upstream stopped publishing images).
 */
public class RustfsTestResource implements QuarkusTestResourceLifecycleManager {

    static final GenericContainer<?> RUSTFS = new GenericContainer<>("rustfs/rustfs:1.1.0")
            .withEnv("RUSTFS_ACCESS_KEY", "megalith")
            .withEnv("RUSTFS_SECRET_KEY", "megalith123")
            .withExposedPorts(9000)
            .waitingFor(Wait.forHttp("/health").forPort(9000));

    @Override
    public Map<String, String> start() {
        RUSTFS.start();
        return Map.of(
                "quarkus.s3.endpoint-override", "http://localhost:" + RUSTFS.getMappedPort(9000),
                "quarkus.s3.path-style-access", "true",
                "quarkus.s3.aws.credentials.static-provider.access-key-id", "megalith",
                "quarkus.s3.aws.credentials.static-provider.secret-access-key", "megalith123"
        );
    }

    @Override
    public void stop() {
        RUSTFS.stop();
    }
}
