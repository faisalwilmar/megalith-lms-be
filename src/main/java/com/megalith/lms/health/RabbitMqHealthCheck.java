package com.megalith.lms.health;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * Readiness check: opens a TCP connection to the RabbitMQ broker.
 * The messaging channels declare themselves only when features use them,
 * so a socket probe is the honest check at this stage.
 */
@Readiness
@ApplicationScoped
public class RabbitMqHealthCheck implements HealthCheck {

    @ConfigProperty(name = "app.rabbitmq.host", defaultValue = "localhost")
    String host;

    @ConfigProperty(name = "app.rabbitmq.port", defaultValue = "5672")
    int port;

    @Override
    public HealthCheckResponse call() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 2000);
            return HealthCheckResponse.named("rabbitmq").up().withData("endpoint", host + ":" + port).build();
        } catch (Exception e) {
            return HealthCheckResponse.named("rabbitmq").down().withData("error", String.valueOf(e.getMessage())).build();
        }
    }
}
