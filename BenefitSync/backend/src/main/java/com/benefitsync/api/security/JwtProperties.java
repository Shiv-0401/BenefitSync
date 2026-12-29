package com.benefitsync.api.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * benefitsync.jwt.* settings. {@code secret} comes from JWT_SECRET and is
 * never logged.
 */
@ConfigurationProperties("benefitsync.jwt")
public record JwtProperties(String secret, boolean allowRandomSecret, Duration ttl) {
    @Override
    public String toString() {
        // Keep the secret out of any accidental logging of this object.
        return "JwtProperties[secret=<hidden>, allowRandomSecret=" + allowRandomSecret + ", ttl=" + ttl + "]";
    }
}
