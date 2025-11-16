/**
 * Implements a substitution cipher where each character in the input is replaced
 * by a corresponding character defined in a custom encoding. The encoding is a
 * permutation of all valid characters in the continuous UTF-16 range specified
 * by `Cipher.MIN_CHAR` and `Cipher.MAX_CHAR`.
 * 
 * @author Kuan Dai
 * @see Cipher.java
 *  CSE 123
 *  P0
 *  TA: Eeshani
 */
package io.cse123hw;

public class Substitution extends Cipher {
    private char[] encoding; // null = no encoding
    private char[] reverseEncoding;

    /**
     * Default constructor
     * Assigns all members = null
     */
    public Substitution() {
        this.encoding = null;
        this.reverseEncoding = null;
    }

    /**
     * Constructs new `Substitution` using given encoding scheme
     * 
     * @param encoding String representing encoding scheme, must be equal
     *                 length as encodable range
     * @throws IllegalArgumentException If `encoding` is null or invalid, as
     *                                  described by `setEncoding`.
     */
    public Substitution(String encoding) throws IllegalArgumentException {
        setEncoding(encoding);
    }

    /**
     * Sets encoding and generates corresponding reverse encoding
     * 
     * @param encoding Representation of target cipher, must be a string of
     *                 length `Cipher.TOTAL_CHARS`
     * @throws IllegalArgumentException if `encoding` is null, contains
     *                                  duplicate characters or out of bounds
     *                                  characters.
     */
    public void setEncoding(String encoding) throws IllegalArgumentException {
        // Invalid cipher
        if (encoding == null || encoding.length() != Cipher.TOTAL_CHARS) {
            throw new IllegalArgumentException();
        }

        this.encoding = new char[encoding.length()];
        for (int i = 0; i < encoding.length(); i++) {
            this.encoding[i] = encoding.charAt(i);
        }

        // Check if all characters are unique and within range
        boolean[] occurred = new boolean[Cipher.TOTAL_CHARS];
        for (char value : this.encoding) {
            if (!isCharInRange(value) || // Out of bounds
                    occurred[(int) value - Cipher.MIN_CHAR]) { // Already seen before
                throw new IllegalArgumentException();
            }
            occurred[(int) value - Cipher.MIN_CHAR] = true;
        }

        // Generate reverse index
        this.reverseEncoding = new char[Cipher.TOTAL_CHARS];
        if (encoding != null) {
            for (int i = 0; i < encoding.length(); i++) {
                reverseEncoding[(int) this.encoding[i]
                        - Cipher.MIN_CHAR] = (char) (Cipher.MIN_CHAR + i);
            }
        }
    }

    /**
     * Encrypts a given string using the current encoding
     * All characters must be between `Cipher.MIN_CHAR` and `Cipher.MAX_CHAR`,
     * inclusive
     * 
     * @param input String to be encrypted, must not be null
     * @return Encrypted string, guarenteed to be equal in length
     * @throws IllegalStateException    if encoding is not set
     * @throws IllegalArgumentException if `input` is null
     */
    @Override
    public String encrypt(String input) throws IllegalStateException {
        if (input == null) {
            throw new IllegalArgumentException();
        }
        if (this.encoding == null) {
            throw new IllegalStateException();
        }

        // Encode
        char[] result = new char[input.length()];
        for (int i = 0; i < input.length(); i++) {
            result[i] = encoding[(int) input.charAt(i) - Cipher.MIN_CHAR];
        }
        return new String(result);
    }

    /**
     * Decodes a given string using current reverse-encoding
     * All characters must be between `Cipher.MIN_CHAR` and `Cipher.MAX_CHAR`,
     * inclusive
     * 
     * @param input String to be decrypted, must not be null
     * @return Decrypted string, guarenteed to be equal in length
     * @throws IllegalStateException    if reverse encoding is not set
     * @throws IllegalArgumentException if `input` is null
     */
    @Override
    public String decrypt(String input) throws IllegalStateException {
        if (input == null) {
            throw new IllegalArgumentException();
        }
        if (this.reverseEncoding == null) {
            throw new IllegalStateException();
        }

        // Decode
        char[] result = new char[input.length()];
        for (int i = 0; i < input.length(); i++) {
            result[i] = reverseEncoding[(int) input.charAt(i) - Cipher.MIN_CHAR];
        }
        return new String(result);
    }
}