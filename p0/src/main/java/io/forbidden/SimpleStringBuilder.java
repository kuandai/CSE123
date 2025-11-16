package io.forbidden;

import java.util.*;

public class SimpleStringBuilder {
    private ArrayList<String> buffer;
    private int length;

    public SimpleStringBuilder() {
        buffer = new ArrayList<>();
        length = 0;
    }

    public SimpleStringBuilder append(String str) {
        buffer.add(str);
        length += str.length();
        return this;
    }

    public SimpleStringBuilder append(char c) {
        String str = Character.toString(c);
        buffer.add(str);
        length += str.length();
        return this;
    }

    public SimpleStringBuilder append(int i) {
        String str = String.valueOf(i);
        buffer.add(str);
        length += str.length();
        return this;
    }

    public SimpleStringBuilder append(long l) {
        String str = String.valueOf(l);
        buffer.add(str);
        length += str.length();
        return this;
    }

    public SimpleStringBuilder append(float f) {
        String str = String.valueOf(f);
        buffer.add(str);
        length += str.length();
        return this;
    }

    public SimpleStringBuilder append(short s) {
        String str = String.valueOf(s);
        buffer.add(str);
        length += str.length();
        return this;
    }

    public SimpleStringBuilder append(double d) {
        String str = String.valueOf(d);
        buffer.add(str);
        length += str.length();
        return this;
    }

    public SimpleStringBuilder append(boolean b) {
        String str = String.valueOf(b);
        buffer.add(str);
        length += str.length();
        return this;
    }

    public String toString() {
        char[] charArray = new char[length];
        int offset = 0;
        for (String str : buffer) {
            for (int i = 0; i < str.length(); i++) {
                charArray[offset] = str.charAt(i);
                offset++;
            }
        }
        return new String(charArray);
    }
}
