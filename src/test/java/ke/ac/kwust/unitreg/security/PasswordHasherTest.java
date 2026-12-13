package ke.ac.kwust.unitreg.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {

    @Test
    void tc6_correctPasswordVerifies() {
        String stored = PasswordHasher.hash("Student@2026".toCharArray());
        assertTrue(PasswordHasher.verify("Student@2026".toCharArray(), stored));
    }

    @Test
    void tc7_wrongPasswordIsRejected() {
        String stored = PasswordHasher.hash("Student@2026".toCharArray());
        assertFalse(PasswordHasher.verify("student@2026".toCharArray(), stored));
    }

    @Test
    void tc8_samePasswordGivesDifferentHashes() {
        // Random salt: two students with the same password do not share a hash.
        assertNotEquals(PasswordHasher.hash("abc".toCharArray()), PasswordHasher.hash("abc".toCharArray()));
    }
}
