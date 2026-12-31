package com.megalith.lms.health;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Readiness check: fetches the OIDC discovery document of the configured realm.
 * No issuer configured means nothing to check; the check reports up with a note.
 */
@Readiness
@ApplicationScoped
public class KeycloakHealthCheck implements HealthCheck {

    @ConfigProperty(name = "quarkus.oidc.auth-server-url")
    java.util.Optional<String> authServerUrl;

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .build();

    @Override
    public HealthCheckResponse call() {
        if (authServerUrl.isEmpty()) {
            return HealthCheckResponse.named("keycloak").up().withData("note", "no issuer configured").build();
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(authServerUrl.get() + "/.well-known/openid-configuration"))
                    .timeout(Duration.ofSeconds(3))
                    .GET()
                    .build();
            HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());
            boolean up = response.statusCode() == 200;
            return HealthCheckResponse.named("keycloak").status(up)
                    .withData("issuer", authServerUrl.get())
                    .build();
        } catch (Exception e) {
            return HealthCheckResponse.named("keycloak").down().withData("error", String.valueOf(e.getMessage())).build();
        }
    }
}
