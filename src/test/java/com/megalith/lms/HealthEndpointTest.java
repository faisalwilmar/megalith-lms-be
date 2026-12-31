package com.megalith.lms;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

/**
 * Infrastructure check for the health endpoints (plan Phase 6).
 * The resources wire the S3 and RabbitMQ checks to ephemeral containers,
 * so every readiness check can pass without the compose stack.
 */
@QuarkusTestResource(RustfsTestResource.class)
@QuarkusTestResource(RabbitMqTestResource.class)
@QuarkusTest
class HealthEndpointTest {

    @Test
    void liveIsUp() {
        given()
                .when().get("/q/health/live")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"));
    }

    @Test
    void readyIsUpWithAllChecks() {
        given()
                .when().get("/q/health/ready")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"))
                // datasource + redis + rustfs + rabbitmq + keycloak at least
                .body("checks.size()", greaterThanOrEqualTo(5));
    }
}
