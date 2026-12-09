package rankmatch.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import rankmatch.model.TurnResult;

/**
 * Computes and formats scores, and picks round winners.
 *
 * <p>WALKTHROUGH: All scoring rules are in this one class. If the scoring rule
 * ever changed, this is the only file you'd need to edit (Single Responsibility).
 * The methods are static because they're pure functions: same input, same output,
 * no state - so there's no need to create an object.
 */
public final class ScoreCalculator {
    // Private constructor: this is a utility class, it should never be instantiated.
    private ScoreCalculator() {
    }

    /**
     * Score = |guess - cardsDealt| / matchesRequired, rounded to 1 decimal place.
     *
     * <p>Worked example: guess 20, actually dealt 28, needed 2 matches
     * -> |20 - 28| / 2 = 8 / 2 = 4.0
     *
     * <p>Math.abs means guessing too high or too low counts the same.
     * Dividing by matchesRequired makes harder targets (more matches) fairer,
     * because the deal varies more when you need more matches.
     *
     * @param guess           the player's guess
     * @param cardsDealt      cards actually dealt
     * @param matchesRequired matches needed (must be positive)
     * @return the rounded score
     * @throws IllegalArgumentException if matchesRequired is not positive or counts are negative
     */
    public static double calculate(int guess, int cardsDealt, int matchesRequired) {
        // Guard clauses: reject impossible values (e.g. dividing by zero).
        if (matchesRequired <= 0) {
            throw new IllegalArgumentException("matchesRequired must be positive");
        }
        if (guess < 0 || cardsDealt < 0) {
            throw new IllegalArgumentException("guess and cardsDealt must not be negative");
        }
        // Cast to double BEFORE dividing; otherwise Java does integer division (9 / 4 = 2).
        double raw = Math.abs(guess - cardsDealt) / (double) matchesRequired;
        // Round to 1 decimal place: multiply by 10, round to whole number, divide by 10.
        // e.g. 2.25 -> 22.5 -> 23 -> 2.3
        return Math.round(raw * 10.0) / 10.0;
    }

    /**
     * Formats a score with exactly one decimal place, matching the spec's %.1f.
     * Locale.ROOT forces a '.' decimal point, even on PCs set to e.g. German ("3,5").
     *
     * @return the score formatted, e.g. "3.5"
     */
    public static String format(double score) {
        return String.format(Locale.ROOT, "%.1f", score);
    }

    /**
     * Finds the winner(s). Per the specification, the HIGHEST numeric score wins.
     * Several results are returned when scores tie, so the UI can announce a tie.
     *
     * <p>Algorithm: a single pass through the list (O(n)), remembering the best
     * score so far and every player who has it.
     *
     * @param results turn results of one round
     * @return all results sharing the top score (empty if input is empty)
     */
    public static List<TurnResult> findWinners(List<TurnResult> results) {
        List<TurnResult> winners = new ArrayList<>();
        double best = Double.NEGATIVE_INFINITY; // lower than any real score
        for (TurnResult r : results) {
            // 1e-9 is a tiny tolerance: comparing doubles with == can be unreliable.
            if (r.getScore() > best + 1e-9) {
                // New outright leader: forget previous winners.
                best = r.getScore();
                winners.clear();
                winners.add(r);
            } else if (Math.abs(r.getScore() - best) <= 1e-9) {
                // Same as the current best: it's a tie, add them too.
                winners.add(r);
            }
        }
        return winners;
    }
}
