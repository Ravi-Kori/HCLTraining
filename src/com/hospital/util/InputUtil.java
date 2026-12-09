package com.hospital.util;

import java.util.Optional;
import java.util.Scanner;

public final class InputUtil {

    private InputUtil() {}

    /** Reads a trimmed line. On end of input it returns "11" so the app exits cleanly. */
    public static String readLine(Scanner in) {
        return in.hasNextLine() ? in.nextLine().strip() : "11";
    }

    public static Optional<Integer> parseInt(String text) {
        if (text == null || text.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Integer.parseInt(text.strip()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
