package rankmatch.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import rankmatch.model.TurnResult;

/** Scoring and winner selection. */
public final class ScoreCalculator {
    private ScoreCalculator() {
    }

    /**
     * Score = |guess - cardsDealt| / matchesRequired, rounded to 1 decimal place.
     *
     * @throws IllegalArgumentException if matchesRequired is not positive or a
     *                                  count is negative
     */
    public static double calculate(int guess, int cardsDealt, int matchesRequired) {
        if (matchesRequired <= 0) {
            throw new IllegalArgumentException("matchesRequired must be positive");
        }
        if (guess < 0 || cardsDealt < 0) {
            throw new IllegalArgumentException("guess and cardsDealt must not be negative");
        }
        double raw = Math.abs(guess - cardsDealt) / (double) matchesRequired;
        return Math.round(raw * 10.0) / 10.0;
    }

    /** Formats with one decimal place; Locale.ROOT guarantees a '.' separator. */
    public static String format(double score) {
        return String.format(Locale.ROOT, "%.1f", score);
    }

    /**
     * Per the specification the highest score wins.
     *
     * @return every result sharing the top score (more than one on a tie)
     */
    public static List<TurnResult> findWinners(List<TurnResult> results) {
        List<TurnResult> winners = new ArrayList<>();
        double best = Double.NEGATIVE_INFINITY;
        for (TurnResult r : results) {
            if (r.getScore() > best + 1e-9) {
                best = r.getScore();
                winners.clear();
                winners.add(r);
            } else if (Math.abs(r.getScore() - best) <= 1e-9) {
                winners.add(r);
            }
        }
        return winners;
    }
}
