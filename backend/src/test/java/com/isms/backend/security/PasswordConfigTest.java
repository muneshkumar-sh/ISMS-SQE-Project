package com.isms.backend.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class PasswordConfigTest {

    private final PasswordEncoder encoder =
            new PasswordConfig().passwordEncoder();

    @Test
    void shouldHashPassword() {
        String rawPassword = "ExamplePassword123!";

        String hashedPassword = encoder.encode(rawPassword);

        assertNotEquals(rawPassword, hashedPassword);
        assertTrue(encoder.matches(rawPassword, hashedPassword));
    }

    @Test
    void shouldRejectIncorrectPassword() {
        String hashedPassword = encoder.encode("CorrectPassword123!");

        assertFalse(encoder.matches("WrongPassword", hashedPassword));
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {
        String password = "ExamplePassword123!";

        String firstHash = encoder.encode(password);
        String secondHash = encoder.encode(password);

        assertNotEquals(firstHash, secondHash);
        assertTrue(encoder.matches(password, firstHash));
        assertTrue(encoder.matches(password, secondHash));
    }
}