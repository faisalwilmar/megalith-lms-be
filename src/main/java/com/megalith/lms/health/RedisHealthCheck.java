package com.megalith.lms.health;

import io.quarkus.redis.datasource.RedisDataSource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

/** Readiness check: writes, reads, and deletes a probe key in Redis. */
@Readiness
@ApplicationScoped
public class RedisHealthCheck implements HealthCheck {

    @Inject
    RedisDataSource redis;

    @Override
    public HealthCheckResponse call() {
        try {
            String key = "health:redis-probe";
            String value = String.valueOf(System.currentTimeMillis());
            redis.value(String.class).set(key, value);
            boolean ok = value.equals(redis.value(String.class).get(key));
            redis.key().del(key);
            return HealthCheckResponse.named("redis").status(ok).build();
        } catch (Exception e) {
            return HealthCheckResponse.named("redis").down().withData("error", String.valueOf(e.getMessage())).build();
        }
    }
}
