package com.benefitsync.api.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtKeyFactoryTest {
    @Test
    void refusesToStartWithoutSecretWhenRandomFallbackIsOff() {
        // This is the postgres profile's setting.
        assertThatThrownBy(() -> JwtKeyFactory.create("", false))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET must be set");
    }

    @Test
    void refusesSecretShorterThan32Bytes() {
        assertThatThrownBy(() -> JwtKeyFactory.create("a".repeat(31), true))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("too short")
                .hasMessageNotContaining("a".repeat(31));
    }

    @Test
    void acceptsA32ByteSecretAndOnlyFallsBackToRandomWhenAllowed() {
        assertThat(JwtKeyFactory.create("b".repeat(32), false).getEncoded()).hasSize(32);
        assertThat(JwtKeyFactory.create(null, true).getEncoded()).hasSize(48);
    }
}
