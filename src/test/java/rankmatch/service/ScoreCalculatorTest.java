package rankmatch.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import rankmatch.model.Card;
import rankmatch.model.Rank;
import rankmatch.model.Suit;
import rankmatch.model.TurnResult;
import rankmatch.model.TurnSetup;

/**
 * WALKTHROUGH: Tests the scoring formula |guess - dealt| / matches (rounded to 1 d.p.),
 * the %.1f formatting, and the winner/tie logic.
 * Each assertEquals compares the expected value with the actual value; the third
 * argument (1e-9) is a tolerance, because doubles shouldn't be compared exactly.
 */
class ScoreCalculatorTest {

    @Test
    void exactGuessScoresZero() {
        assertEquals(0.0, ScoreCalculator.calculate(20, 20, 3), 1e-9);
    }

    @Test
    void scoreIsAbsoluteDifferenceOverMatches() {
        assertEquals(5.0, ScoreCalculator.calculate(30, 20, 2), 1e-9);
        assertEquals(5.0, ScoreCalculator.calculate(10, 20, 2), 1e-9);
        assertEquals(3.3, ScoreCalculator.calculate(30, 20, 3), 1e-9);
        assertEquals(2.5, ScoreCalculator.calculate(30, 20, 4), 1e-9);
    }

    @Test
    void formatsToOneDecimalPlace() {
        assertEquals("3.3", ScoreCalculator.format(ScoreCalculator.calculate(30, 20, 3)));
        assertEquals("0.0", ScoreCalculator.format(0));
        assertEquals("25.0", ScoreCalculator.format(25));
    }

    @Test
    void extremeBoundaries() {
        assertEquals(25.0, ScoreCalculator.calculate(52, 2, 2), 1e-9);
        assertEquals(12.5, ScoreCalculator.calculate(52, 2, 4), 1e-9);
    }

    @Test
    void invalidArgumentsRejected() {
        assertThrows(IllegalArgumentException.class, () -> ScoreCalculator.calculate(1, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> ScoreCalculator.calculate(-1, 1, 2));
        assertThrows(IllegalArgumentException.class, () -> ScoreCalculator.calculate(1, -1, 2));
    }

    private static TurnResult result(String name, int guess, int dealt, double score) {
        TurnSetup s = new TurnSetup(name, Rank.ACE, 2, guess);
        return new TurnResult(s, Collections.nCopies(dealt, new Card(Rank.TWO, Suit.CLUBS)),
                Arrays.asList(1, 2), score);
    }

    @Test
    void highestScoreWinsAndTiesAreAllReturned() {
        TurnResult a = result("A", 10, 10, 1.0);
        TurnResult b = result("B", 10, 10, 4.5);
        TurnResult c = result("C", 10, 10, 4.5);
        List<TurnResult> w = ScoreCalculator.findWinners(Arrays.asList(a, b, c));
        assertEquals(2, w.size());
        assertTrue(w.contains(b) && w.contains(c));
        assertEquals(1, ScoreCalculator.findWinners(Arrays.asList(a, b)).size());
        assertEquals(1, ScoreCalculator.findWinners(Collections.singletonList(a)).size());
        assertTrue(ScoreCalculator.findWinners(Collections.emptyList()).isEmpty());
    }

    @Test
    void allZeroScoresTie() {
        List<TurnResult> w = ScoreCalculator.findWinners(
                Arrays.asList(result("A", 5, 5, 0.0), result("B", 5, 5, 0.0)));
        assertEquals(2, w.size());
    }
}
