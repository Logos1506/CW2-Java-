package rankmatch.service;

import java.util.Locale;
import rankmatch.model.Deck;

/**
 * Hypergeometric / negative hypergeometric statistics for a 52-card deck
 * with 4 cards of each rank.
 */
public final class ProbabilityService {
    private static final int N = Deck.SIZE;
    private static final int K = 4;

    /** Expected cards needed for k matches: k(N+1)/(K+1). */
    public double expectedCards(int k) {
        checkK(k);
        return k * (N + 1.0) / (K + 1.0);
    }

    /** Standard deviation of the negative hypergeometric distribution. */
    public double standardDeviation(int k) {
        checkK(k);
        double variance = (double) k * (N - K) * (N + 1.0) * (K + 1 - k)
                / ((K + 1.0) * (K + 1.0) * (K + 2.0));
        return Math.sqrt(variance);
    }

    /**
     * P(k-th match within n cards) = P(at least k matches in the first n cards),
     * i.e. the sum over j = k..4 of C(4, j) C(48, n - j) / C(52, n).
     */
    public double probabilityWithin(int k, int n) {
        checkK(k);
        if (n < 0 || n > N) {
            throw new IllegalArgumentException("n must be 0-" + N);
        }
        if (n < k) {
            return 0.0;
        }
        double total = 0.0;
        double denom = choose(N, n);
        for (int j = k; j <= K; j++) {
            total += choose(K, j) * choose(N - K, n - j) / denom;
        }
        return Math.min(1.0, total);
    }

    public String hint(int k) {
        return String.format(Locale.ROOT,
                "Hint: on average %.1f cards are needed for %d matches (std dev %.1f).",
                expectedCards(k), k, standardDeviation(k));
    }

    /** Post-turn commentary: lucky if p <= 20%, unlucky if p >= 80%. */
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
        return String.format(Locale.ROOT,
                "Analysis: expected %.1f cards, you needed %d (%+.1f).%n"
                        + "          Chance of needing %d cards or fewer: %.1f%%.%n"
                        + "          %s",
                expected, dealt, dealt - expected, dealt, p * 100.0, verdict);
    }

    /** Binomial coefficient as a running product, since factorials overflow. */
    static double choose(int n, int r) {
        if (r < 0 || r > n) {
            return 0.0;
        }
        int rr = Math.min(r, n - r);
        double result = 1.0;
        for (int i = 1; i <= rr; i++) {
            result = result * (n - rr + i) / i;
        }
        return result;
    }

    private static void checkK(int k) {
        if (k < 1 || k > K) {
            throw new IllegalArgumentException("k must be 1-" + K);
        }
    }
}
