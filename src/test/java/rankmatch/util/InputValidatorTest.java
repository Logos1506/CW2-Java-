package rankmatch.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * WALKTHROUGH: Tests that every kind of bad input (null, empty, spaces, letters,
 * decimals, out-of-range, huge numbers) is rejected without throwing an exception.
 */
class InputValidatorTest {

    @Test
    void parsesValidIntegersInRange() {
        assertEquals(3, InputValidator.parseIntInRange(" 3 ", 1, 4).getAsInt());
        assertEquals(1, InputValidator.parseIntInRange("1", 1, 4).getAsInt());
        assertEquals(4, InputValidator.parseIntInRange("+4", 1, 4).getAsInt());
    }

    @Test
    void rejectsBadIntegers() {
        for (String s : new String[] {null, "", "  ", "abc", "1.5", "0", "5", "-1", "1e3", "99999999999999",
                "3 4", "٣"}) {
            assertTrue(InputValidator.parseIntInRange(s, 1, 4).isEmpty(), "should reject: " + s);
        }
    }

    @Test
    void nameValidation() {
        assertTrue(InputValidator.isValidName("Alice"));
        assertTrue(InputValidator.isValidName("  Bob  "));
        assertFalse(InputValidator.isValidName(""));
        assertFalse(InputValidator.isValidName("   "));
        assertFalse(InputValidator.isValidName(null));
        assertFalse(InputValidator.isValidName("a,b"));
        assertFalse(InputValidator.isValidName("x".repeat(21)));
        assertTrue(InputValidator.isValidName("x".repeat(20)));
        assertFalse(InputValidator.isValidName("bad\tname"));
    }

    @Test
    void yesNo() {
        assertTrue(InputValidator.parseYesNo("Y").get());
        assertTrue(InputValidator.parseYesNo(" yes ").get());
        assertFalse(InputValidator.parseYesNo("No").get());
        assertTrue(InputValidator.parseYesNo("maybe").isEmpty());
        assertTrue(InputValidator.parseYesNo(null).isEmpty());
    }
}
