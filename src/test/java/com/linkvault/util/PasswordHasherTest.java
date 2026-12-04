package com.linkvault.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {

    @Test
    void hashProducesSaltedHashAndMatchesCorrectPassword() {
        String hash1 = PasswordHasher.hash("secret123");
        String hash2 = PasswordHasher.hash("secret123");

        assertNotEquals(hash1, hash2);
        assertNotEquals("secret123", hash1);
        assertTrue(PasswordHasher.matches("secret123", hash1));
        assertTrue(PasswordHasher.matches("secret123", hash2));
        assertFalse(PasswordHasher.matches("wrongpass", hash1));
    }

    @Test
    void matchesHandlesMalformedOrNullStoredHashes() {
        assertFalse(PasswordHasher.matches("secret123", null));
        assertFalse(PasswordHasher.matches(null, "abc:def"));
        assertFalse(PasswordHasher.matches("secret123", "not-a-valid-hash"));
    }

    @Test
    void hashRejectsBlankPasswords() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(""));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash("   "));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(null));
    }
}
