package com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SecureTemporaryPasswordGeneratorTest {

    @Test
    void shouldGenerateTwelveCharPasswordWithMixedCharacterClassesAndNoAmbiguousChars() {
        SecureTemporaryPasswordGenerator generator = new SecureTemporaryPasswordGenerator();

        for (int i = 0; i < 20; i++) {
            String password = generator.generate();
            assertThat(password).hasSize(12);
            assertThat(password).matches(".*[A-Z].*");
            assertThat(password).matches(".*[a-z].*");
            assertThat(password).matches(".*\\d.*");
            assertThat(password).matches(".*[!@#$%&*?].*");
            assertThat(password).doesNotContain("0", "O", "I", "l", "1");
        }
    }
}
