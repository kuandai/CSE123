/**
 * @author Kuan Dai
 * CSE 123
 * P0
 * TA: Eeshani
 * 
 * Unit tests for `Substitution` error handling
 */
package io.cse123hw;
import org.junit.jupiter.api.*;

import io.cse123hw.Cipher;
import io.cse123hw.Substitution;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import java.util.*;

public class SubstitutionTest {
    @Test
    @DisplayName("TestSubstitutionNullEncoding")
    public void testCipherNullEncoding() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Substitution(null);
        });
    }

    @Test
    @DisplayName("TestSubstitutionWrongLength")
    public void testSubstitutionInvalidCipher() {
        // Incorrect Length
        assertThrows(IllegalArgumentException.class, () -> {
            new Substitution("ABCDEFG");
        });

        // Duplicate
        assertThrows(IllegalArgumentException.class, () -> {
            new Substitution("ABCDEFGHIJKLMNOPQRSTUVWXYY");
        });

        // Out of bounds
        assertThrows(IllegalArgumentException.class, () -> {
            new Substitution("ABCDEFGHIJKLMNOPQRSTUVWXY1");
        });
    }

    @Test
    @DisplayName("TestSubstitutionEncodingNotSet")
    public void testSubstitutionEncodingNotSet() {
        Substitution cipher = new Substitution(); // Encoding not set
        assertThrows(IllegalStateException.class, () -> {
            cipher.encrypt("TEST");
        });
        assertThrows(IllegalStateException.class, () -> {
            cipher.decrypt("TEST");
        });
    }
}