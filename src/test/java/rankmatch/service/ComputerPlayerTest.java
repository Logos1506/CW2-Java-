package rankmatch.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;
import rankmatch.model.Rank;
import rankmatch.model.TurnSetup;

/**
 * WALKTHROUGH: Tests the automated player - name detection, the expected-value
 * guess (k x 53 / 5), and that 2000 random setups are ALL valid while still
 * covering every match count (3) and every rank (13).
 */
class ComputerPlayerTest {

    @Test
    void nameDetectionIsCaseInsensitive() {
        assertTrue(ComputerPlayer.isComputer("Computer"));
        assertTrue(ComputerPlayer.isComputer("computer"));
        assertTrue(ComputerPlayer.isComputer("  COMPUTER "));
        assertFalse(ComputerPlayer.isComputer("Comp"));
        assertFalse(ComputerPlayer.isComputer("Computer2"));
        assertFalse(ComputerPlayer.isComputer(""));
        assertFalse(ComputerPlayer.isComputer(null));
    }

    @Test
    void guessUsesExpectedValueFormula() {
        assertEquals(21, ComputerPlayer.calculateGuess(2)); // 21.2
        assertEquals(32, ComputerPlayer.calculateGuess(3)); // 31.8
        assertEquals(42, ComputerPlayer.calculateGuess(4)); // 42.4
    }

    @Test
    void setupsAreAlwaysValidAndCoverAllChoices() {
        ComputerPlayer cp = new ComputerPlayer(new Random(42));
        Set<Integer> matches = new HashSet<>();
        Set<Rank> ranks = new HashSet<>();
        for (int i = 0; i < 2000; i++) {
            TurnSetup s = cp.chooseSetup("Computer");
            assertTrue(s.getMatchesRequired() >= 2 && s.getMatchesRequired() <= 4);
            assertTrue(s.getGuess() >= s.getMatchesRequired() && s.getGuess() <= 52);
            assertEquals(ComputerPlayer.calculateGuess(s.getMatchesRequired()), s.getGuess());
            matches.add(s.getMatchesRequired());
            ranks.add(s.getTargetRank());
        }
        assertEquals(3, matches.size());
        assertEquals(13, ranks.size());
    }

    @Test
    void nullRandomRejected() {
        assertThrows(NullPointerException.class, () -> new ComputerPlayer(null));
    }
}
