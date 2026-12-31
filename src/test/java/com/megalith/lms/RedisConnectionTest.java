package com.megalith.lms;

import io.quarkus.redis.datasource.RedisDataSource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Infrastructure connectivity check for Redis (plan Phase 2).
 * Proves the application can write and read a value through RedisDataSource.
 */
@QuarkusTest
class RedisConnectionTest {

    @Inject
    RedisDataSource redisDataSource;

    @Test
    void setAndGetRoundTrip() {
        String key = "phase2:roundtrip";
        String value = "it-works-" + System.currentTimeMillis();

        redisDataSource.value(String.class).set(key, value);
        assertEquals(value, redisDataSource.value(String.class).get(key));

        redisDataSource.value(String.class).getdel(key);
        assertNull(redisDataSource.value(String.class).get(key));
    }
}
