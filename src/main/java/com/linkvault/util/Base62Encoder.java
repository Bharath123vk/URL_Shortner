package com.linkvault.util;

/**
 * Utility for Base62 encoding and decoding of non-negative numeric IDs.
 */
public final class Base62Encoder {

    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int BASE = ALPHABET.length();

    private Base62Encoder() {
    }

    /**
     * Encodes a non-negative numeric ID into a Base62 string.
     */
    public static String encode(long id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID must be non-negative");
        }
        if (id == 0) {
            return String.valueOf(ALPHABET.charAt(0));
        }

        StringBuilder encoded = new StringBuilder();
        long remaining = id;
        while (remaining > 0) {
            int remainder = (int) (remaining % BASE);
            encoded.append(ALPHABET.charAt(remainder));
            remaining /= BASE;
        }
        return encoded.reverse().toString();
    }

    /**
     * Decodes a Base62 string back into its numeric ID.
     */
    public static long decode(String shortCode) {
        if (shortCode == null || shortCode.isEmpty()) {
            throw new IllegalArgumentException("Short code must not be null or empty");
        }

        long decoded = 0;
        for (int i = 0; i < shortCode.length(); i++) {
            int index = ALPHABET.indexOf(shortCode.charAt(i));
            if (index == -1) {
                throw new IllegalArgumentException("Invalid Base62 character: " + shortCode.charAt(i));
            }
            decoded = Math.addExact(Math.multiplyExact(decoded, BASE), index);
        }
        return decoded;
    }
}
