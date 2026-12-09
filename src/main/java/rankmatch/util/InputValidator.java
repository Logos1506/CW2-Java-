package rankmatch.util;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.regex.Pattern;

/**
 * Pure, exception-free parsing helpers for user input.
 *
 * <p>WALKTHROUGH: Every piece of text the user types goes through here first.
 * None of these methods ever throw an exception - invalid input simply returns
 * "empty" (or false), and the console then asks the user again.
 * Because there is no Scanner/console code in here, every rule is easy to unit test.
 */
public final class InputValidator {
    /** Longest accepted player name. */
    public static final int MAX_NAME_LENGTH = 20;

    // Regular expression for a whole number: optional +/- sign, then 1 to 9 digits.
    // Limiting it to 9 digits means the number always fits in an int, so
    // Integer.parseInt below can never throw NumberFormatException for "too big".
    private static final Pattern INTEGER = Pattern.compile("[+-]?\\d{1,9}");

    // Utility class - no objects needed.
    private InputValidator() {
    }

    /**
     * Parses an integer within an inclusive range.
     *
     * <p>Examples with range 1-4: "3" -> 3, " 3 " -> 3, "abc" -> empty,
     * "" -> empty, "1.5" -> empty, "7" -> empty (out of range).
     *
     * @return the value, or empty for null, blank, non-numeric or out-of-range text
     */
    public static OptionalInt parseIntInRange(String text, int min, int max) {
        if (text == null) {
            return OptionalInt.empty();
        }
        String t = text.trim();
        // Check the format FIRST, so we never rely on catching an exception.
        if (!INTEGER.matcher(t).matches()) {
            return OptionalInt.empty();
        }
        int v = Integer.parseInt(t.startsWith("+") ? t.substring(1) : t);
        // Then check the range.
        return (v >= min && v <= max) ? OptionalInt.of(v) : OptionalInt.empty();
    }

    /**
     * A valid name is non-blank after trimming, at most {@link #MAX_NAME_LENGTH}
     * characters, and has no control characters or commas (commas would break the CSV files).
     */
    public static boolean isValidName(String name) {
        if (name == null) {
            return false;
        }
        String t = name.trim();
        if (t.isEmpty() || t.length() > MAX_NAME_LENGTH) {
            return false;
        }
        // Check each character individually.
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (Character.isISOControl(c) || c == ',') {
                return false;
            }
        }
        return true;
    }

    /**
     * Interprets a yes/no answer.
     * Returns Optional&lt;Boolean&gt; so there are THREE outcomes: yes, no, or "didn't understand".
     *
     * @return TRUE for y/yes, FALSE for n/no (case-insensitive), empty otherwise
     */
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
