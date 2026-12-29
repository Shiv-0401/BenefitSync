package com.benefitsync.api.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/** Turns JWT_SECRET into an HS256 key, refusing secrets that are missing or too short. */
final class JwtKeyFactory {
    /** HS256 needs a key of at least 256 bits. */
    static final int MIN_SECRET_BYTES = 32;

    private static final Logger log = LoggerFactory.getLogger(JwtKeyFactory.class);

    private JwtKeyFactory() {
    }

    static SecretKey create(String secret, boolean allowRandomSecret) {
        if (secret == null || secret.isBlank()) {
            if (!allowRandomSecret) {
                throw new IllegalStateException(
                        "JWT_SECRET must be set (at least " + MIN_SECRET_BYTES + " bytes) for this profile.");
            }
            byte[] random = new byte[48];
            new SecureRandom().nextBytes(random);
            log.warn("JWT_SECRET is not set: using a random signing key for this run. "
                    + "Everyone is logged out when the app restarts.");
            return new SecretKeySpec(random, "HmacSHA256");
        }
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("JWT_SECRET is too short: HS256 needs at least "
                    + MIN_SECRET_BYTES + " bytes, got " + bytes.length + ". Generate one with: openssl rand -base64 48");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}
