package com.megalith.lms;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

import java.util.HashMap;
import java.util.Map;

/**
 * Starts a pinned RabbitMQ container for the test profile and injects the connector config.
 * Quarkus 4 has no Dev Services for RabbitMQ, so this resource fills that role.
 */
public class RabbitMqTestResource implements QuarkusTestResourceLifecycleManager {

    static final GenericContainer<?> RABBITMQ = new GenericContainer<>("rabbitmq:4.4.2-management")
            .withEnv("RABBITMQ_DEFAULT_USER", "megalith")
            .withEnv("RABBITMQ_DEFAULT_PASS", "megalith")
            .withExposedPorts(5672)
            .waitingFor(Wait.forListeningPort());

    @Override
    public Map<String, String> start() {
        RABBITMQ.start();
        String host = RABBITMQ.getHost();
        String port = String.valueOf(RABBITMQ.getMappedPort(5672));

        Map<String, String> props = new HashMap<>();
        // Global connector defaults...
        props.put("rabbitmq.host", host);
        props.put("rabbitmq.port", port);
        props.put("rabbitmq.username", "megalith");
        props.put("rabbitmq.password", "megalith");
        // ...and explicit per-channel configuration. One direction per channel name (SRMSG00073).
        props.put("mp.messaging.outgoing.phase5-out.connector", "smallrye-rabbitmq");
        props.put("mp.messaging.outgoing.phase5-out.host", host);
        props.put("mp.messaging.outgoing.phase5-out.port", port);
        props.put("mp.messaging.outgoing.phase5-out.username", "megalith");
        props.put("mp.messaging.outgoing.phase5-out.password", "megalith");
        // Must match the routing key of the queue binding, or the broker drops
        // the message silently (basic.publish is non-mandatory by default).
        props.put("mp.messaging.outgoing.phase5-out.default-routing-key", "phase5-key");
        props.put("mp.messaging.incoming.phase5-in.connector", "smallrye-rabbitmq");
        props.put("mp.messaging.incoming.phase5-in.host", host);
        props.put("mp.messaging.incoming.phase5-in.port", port);
        props.put("mp.messaging.incoming.phase5-in.username", "megalith");
        props.put("mp.messaging.incoming.phase5-in.password", "megalith");
        // Shared exchange with a bound queue, so publish and consume meet.
        props.put("mp.messaging.outgoing.phase5-out.exchange.name", "phase5-exchange");
        props.put("mp.messaging.outgoing.phase5-out.routing-keys", "phase5-key");
        props.put("mp.messaging.incoming.phase5-in.exchange.name", "phase5-exchange");
        props.put("mp.messaging.incoming.phase5-in.queue.name", "phase5-queue");
        props.put("mp.messaging.incoming.phase5-in.routing-keys", "phase5-key");
        // Endpoint for the RabbitMQ readiness health check (see RabbitMqHealthCheck).
        props.put("app.rabbitmq.host", host);
        props.put("app.rabbitmq.port", port);
        return props;
    }

    @Override
    public void stop() {
        RABBITMQ.stop();
    }
}
