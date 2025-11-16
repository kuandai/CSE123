/**
 * @author Kuan Dai
 * CSE 123
 * P0
 * TA: Eeshani
 * 
 * Encapsulation of multiple ciphers, applied in order
 */
package io.cse123hw;

import java.util.*;

public class MultiCipher extends Cipher {
    private List<Cipher> ciphers;

    /**
     * Create an encoding scheme based on collection of ciphers
     * 
     * @param ciphers Collection of ciphers, to be applied in order
     * @throws IllegalArgumentException If `ciphers` is null
     */
    public MultiCipher(List<Cipher> ciphers) throws IllegalArgumentException {
        if (ciphers == null) {
            throw new IllegalArgumentException();
        }
        this.ciphers = ciphers;
    }

    @Override
    /**
     * Encrypts given string by applying specified cipher list in order
     * 
     * @param input String to encrypt. Must be within encodable range
     *              [`Ciphers.MIN_CHAR`, `Ciphers.MAX_CHAR`]. See `Cipher.java
     *              for more information
     * @return Encrypted string
     * @throws IllegalArgumentException if `input` is null
     */
    public String encrypt(String input) {
        if (input == null) {
            throw new IllegalArgumentException();
        }
        String output = input;
        for (Cipher c : ciphers) {
            output = c.encrypt(output);
        }
        return output;
    }

    @Override
    /**
     * Decrypts given string by applying each cipher in reverse order
     * 
     * @param input String to decrypt - Must be within encodable range
     *              [`Ciphers.MIN_CHAR`, `Ciphers.MAX_CHAR`]. See `Cipher.java
     *              for more information
     * @return Decrypted string
     * @throws IllegalArgumentException if `input` is null
     */
    public String decrypt(String input) {
        if (input == null) {
            throw new IllegalArgumentException();
        }
        String output = input;
        for (int i = ciphers.size() - 1; i >= 0; i--) {
            output = this.ciphers.get(i).decrypt(output);
        }
        return output;
    }

}