package com.megalith.lms;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Infrastructure connectivity check for Keycloak (plan Phase 4).
 * Proves that the imported realm issues a token through the password grant.
 * No endpoints are secured yet. This is infrastructure proof only.
 */
@QuarkusTest
class KeycloakTokenTest {

    @Inject
    @ConfigProperty(name = "quarkus.oidc.auth-server-url")
    String authServerUrl;

    @Test
    void passwordGrantIssuesToken() {
        given()
                .contentType(io.restassured.http.ContentType.URLENC)
                .formParam("grant_type", "password")
                .formParam("client_id", "lms-backend")
                .formParam("username", "test-user")
                .formParam("password", "test-password")
                .when()
                .post(authServerUrl + "/protocol/openid-connect/token")
                .then()
                .statusCode(200)
                .body("access_token", notNullValue());
    }
}
