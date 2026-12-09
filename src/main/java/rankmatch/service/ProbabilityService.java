package rankmatch.service;

import java.util.Locale;
import rankmatch.model.Deck;

/**
 * Probability maths for the Level 9 "Hint" and "Post-Turn Analysis" features.
 *
 * <p>WALKTHROUGH: The question the game asks is "how many cards until I see
 * k cards of my rank?". In probability, this is described by the
 * <b>negative hypergeometric distribution</b>: drawing WITHOUT replacement
 * from a population (52 cards) that contains a fixed number of "successes"
 * (the 4 cards of the chosen rank), until k successes have appeared.
 *
 * <p>The class gives us three things:
 * <ul>
 *   <li>{@link #expectedCards} - the average number of cards needed,</li>
 *   <li>{@link #standardDeviation} - how much that number usually varies,</li>
 *   <li>{@link #probabilityWithin} - the chance of finishing within n cards,
 *       which tells us how lucky or unlucky a particular deal was.</li>
 * </ul>
 */
public final class ProbabilityService {
    private static final int N = Deck.SIZE; // population size: 52 cards
    private static final int K = 4;         // "successes" in the population: 4 of each rank

    /**
     * Expected number of cards dealt to see the k-th match.
     * Formula: k (N+1) / (K+1) = k x 53 / 5.
     * (Same reasoning as {@link ComputerPlayer#calculateGuess}: 4 matches split
     * the deck into 5 equal-on-average gaps.)
     *
     * @param k matches required (1-4)
     * @return expected cards, e.g. 21.2 for k = 2
     */
    public double expectedCards(int k) {
        checkK(k);
        return k * (N + 1.0) / (K + 1.0);
    }

    /**
     * Standard deviation of the cards needed for k matches.
     * This tells the player how "spread out" the results usually are:
     * most deals land within about one standard deviation of the average.
     *
     * <p>Variance formula of the negative hypergeometric distribution:
     * k (N-K) (N+1) (K+1-k) / ((K+1)^2 (K+2)); the standard deviation is its square root.
     *
     * @param k matches required (1-4)
     * @return standard deviation
     */
    public double standardDeviation(int k) {
        checkK(k);
        double variance = (double) k * (N - K) * (N + 1.0) * (K + 1 - k)
                / ((K + 1.0) * (K + 1.0) * (K + 2.0));
        return Math.sqrt(variance);
    }

    /**
     * Probability that the k-th match has appeared within the first n cards.
     *
     * <p>WALKTHROUGH: "the k-th match is within n cards" is the same as
     * "the first n cards contain at least k matches". That second question is a
     * classic <b>hypergeometric</b> probability:
     * <pre>
     *   P(exactly j matches in n cards) = C(4, j) x C(48, n - j) / C(52, n)
     * </pre>
     * i.e. (ways to choose j of the 4 matching cards) x (ways to choose the rest
     * from the 48 others) / (all ways to choose n cards). We add this up for
     * j = k, k+1, ..., 4.
     *
     * @param k matches required (1-4)
     * @param n cards dealt (0-52)
     * @return probability in [0, 1]
     */
    public double probabilityWithin(int k, int n) {
        checkK(k);
        if (n < 0 || n > N) {
            throw new IllegalArgumentException("n must be 0-" + N);
        }
        if (n < k) {
            return 0.0; // impossible: you can't find 3 matches in 2 cards
        }
        double total = 0.0;
        double denom = choose(N, n); // total ways to pick n cards from 52
        for (int j = k; j <= K; j++) {
            total += choose(K, j) * choose(N - K, n - j) / denom;
        }
        return Math.min(1.0, total); // guard against tiny floating-point overshoot
    }

    /**
     * Hint shown to a human player BEFORE they make their guess.
     *
     * @return one-line pre-guess hint for the player
     */
    public String hint(int k) {
        return String.format(Locale.ROOT,
                "Hint: on average %.1f cards are needed for %d matches (std dev %.1f).",
                expectedCards(k), k, standardDeviation(k));
    }

    /**
     * Analysis shown AFTER a turn: how did this deal compare to the average?
     *
     * <p>We look at the probability of finishing within this many cards:
     * <ul>
     *   <li>20% or less -> only 1 in 5 deals is this quick -> "Lucky"</li>
     *   <li>80% or more -> 4 in 5 deals are quicker than this -> "Unlucky"</li>
     *   <li>anything in between -> "Fairly typical"</li>
     * </ul>
     *
     * @param k     matches required
     * @param dealt cards actually dealt
     * @return multi-line commentary
     */
    public String analyse(int k, int dealt) {
        double expected = expectedCards(k);
        double p = probabilityWithin(k, dealt);
        String verdict;
        if (p <= 0.20) {
            verdict = "Lucky deal: the matches came much earlier than usual.";
        } else if (p >= 0.80) {
            verdict = "Unlucky deal: the matches took much longer than usual.";
        } else {
            verdict = "Fairly typical deal.";
        }
        // %+.1f prints the sign, so it shows e.g. "+6.8" or "-8.8" vs the average.
        return String.format(Locale.ROOT,
                "Analysis: expected %.1f cards, you needed %d (%+.1f).%n"
                        + "          Chance of needing %d cards or fewer: %.1f%%.%n"
                        + "          %s",
                expected, dealt, dealt - expected, dealt, p * 100.0, verdict);
    }

    /**
     * Binomial coefficient C(n, r) = "n choose r" = number of ways to pick r items from n.
     *
     * <p>Computed as a running product rather than with factorials, because
     * 52! is far too big for any Java number type. Using double avoids overflow
     * (C(52, 26) is about 4.96 x 10^14).
     *
     * @return C(n, r), or 0 when r is out of range
     */
    static double choose(int n, int r) {
        if (r < 0 || r > n) {
            return 0.0;
        }
        int rr = Math.min(r, n - r); // symmetry: C(n, r) == C(n, n - r), use the smaller one
        double result = 1.0;
        for (int i = 1; i <= rr; i++) {
            result = result * (n - rr + i) / i;
        }
        return result;
    }

    /** Validates k: you can look for between 1 and 4 matches (only 4 cards per rank exist). */
    private static void checkK(int k) {
        if (k < 1 || k > K) {
            throw new IllegalArgumentException("k must be 1-" + K);
        }
    }
}
