/**
 * @author Kuan Dai
 * CSE 123
 * P0
 * TA: Eeshani
 * Caesar shift cipher, a subset of substitution ciphers
 * Generates correct substitution encoding for a given shift value
 */
package io.cse123hw;

public class CaesarShift extends Substitution {
    /**
     * Constructs a Caesar shift cipher based on a given shift value
     * 
     * @param shift Number of elements cipher should shift
     */
    public CaesarShift(int shift) {
        if (shift < 0) {
            throw new IllegalArgumentException();
        }
        int shiftMod = shift % Cipher.TOTAL_CHARS;
        char[] encoding = new char[Cipher.TOTAL_CHARS];
        int count = 0;
        for (int i = Cipher.MIN_CHAR + shiftMod; i <= Cipher.MAX_CHAR; i++) {
            encoding[count++] = (char) i;
        }
        for (int i = Cipher.MIN_CHAR; i < Cipher.MIN_CHAR + shiftMod; i++) {
            encoding[count++] = (char) i;
        }
        setEncoding(new String(encoding));
    }
}