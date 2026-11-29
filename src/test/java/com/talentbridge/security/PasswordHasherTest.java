package com.talentbridge.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {
    @Test
    void hashesUseDifferentSaltsAndVerifyTheOriginalPassword() {
        String firstHash = PasswordHasher.hash("review-two-password");
        String secondHash = PasswordHasher.hash("review-two-password");

        assertNotEquals(firstHash, secondHash, "Each hash should use a fresh random salt");
        assertTrue(PasswordHasher.verify("review-two-password", firstHash));
        assertTrue(PasswordHasher.verify("review-two-password", secondHash));
        assertFalse(PasswordHasher.verify("different-password", firstHash));
    }

    @Test
    void malformedStoredHashesFailSafely() {
        assertFalse(PasswordHasher.verify("anything", ""));
        assertFalse(PasswordHasher.verify("anything", "not-a-pbkdf2-hash"));
        assertFalse(PasswordHasher.verify("anything", "120000:%%%:%%%"));
    }
}

