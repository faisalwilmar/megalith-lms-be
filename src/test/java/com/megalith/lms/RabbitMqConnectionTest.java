package com.megalith.lms;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Infrastructure connectivity check for RabbitMQ (plan Phase 5).
 * Publishes on a test-only outgoing channel and consumes on a test-only incoming channel.
 */
@QuarkusTestResource(RabbitMqTestResource.class)
@QuarkusTest
class RabbitMqConnectionTest {

    static final List<String> RECEIVED = new CopyOnWriteArrayList<>();

    /** Test-only consumer. Features define their own channels later. */
    @ApplicationScoped
    static class Phase5Consumer {
        @Incoming("phase5-in")
        void receive(String message) {
            RECEIVED.add(message);
        }
    }

    @Inject
    @Channel("phase5-out")
    Emitter<String> emitter;

    @Test
    void publishConsumeRoundTrip() {
        String message = "rabbitmq-roundtrip-" + System.currentTimeMillis();
        emitter.send(message);

        long deadline = System.currentTimeMillis() + 15_000;
        while (System.currentTimeMillis() < deadline) {
            if (RECEIVED.contains(message)) {
                break;
            }
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        assertTrue(RECEIVED.contains(message), "message did not arrive within 15s: " + RECEIVED);
    }
}
