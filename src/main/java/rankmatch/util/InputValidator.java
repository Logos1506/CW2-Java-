package rankmatch.util;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.regex.Pattern;

/** Exception-free parsing of user input. */
public final class InputValidator {
    public static final int MAX_NAME_LENGTH = 20;

    // At most 9 digits, so the value always fits in an int.
    private static final Pattern INTEGER = Pattern.compile("[+-]?\\d{1,9}");

    private InputValidator() {
    }

    /** @return the value, or empty for blank, non-numeric or out-of-range text */
    public static OptionalInt parseIntInRange(String text, int min, int max) {
        if (text == null) {
            return OptionalInt.empty();
        }
        String t = text.trim();
        if (!INTEGER.matcher(t).matches()) {
            return OptionalInt.empty();
        }
        int v = Integer.parseInt(t.startsWith("+") ? t.substring(1) : t);
        return (v >= min && v <= max) ? OptionalInt.of(v) : OptionalInt.empty();
    }

    /**
     * Names must be 1-20 characters with no commas (they would break the score
     * files).
     */
    public static boolean isValidName(String name) {
        if (name == null) {
            return false;
        }
        String t = name.trim();
        if (t.isEmpty() || t.length() > MAX_NAME_LENGTH) {
            return false;
        }
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (Character.isISOControl(c) || c == ',') {
                return false;
            }
        }
        return true;
    }

    /** @return true for y/yes, false for n/no, empty otherwise */
    public static Optional<Boolean> parseYesNo(String text) {
        if (text == null) {
            return Optional.empty();
        }
        String t = text.trim().toLowerCase();
        if (t.equals("y") || t.equals("yes")) {
            return Optional.of(Boolean.TRUE);
        }
        if (t.equals("n") || t.equals("no")) {
            return Optional.of(Boolean.FALSE);
        }
        return Optional.empty();
    }
}
