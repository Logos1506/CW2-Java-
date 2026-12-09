package rankmatch.service;

import java.util.Objects;
import java.util.Random;
import rankmatch.model.Deck;
import rankmatch.model.Rank;
import rankmatch.model.TurnSetup;

/**
 * Automated player (Level 7).
 *
 * <p>WALKTHROUGH: If someone enters the name "Computer", the game asks this class
 * to make all the choices instead of prompting the user:
 * <ul>
 *   <li>the rank and match count are picked at random (any choice is equally good),</li>
 *   <li>but the GUESS is calculated statistically, not randomly - it uses the
 *       expected (average) number of cards needed, which is the smartest guess.</li>
 * </ul>
 */
public final class ComputerPlayer {
    /** Reserved player name (case-insensitive) that triggers automated play. */
    public static final String NAME = "Computer";

    private final Random random;

    /**
     * @param random source of randomness for rank and match count
     *               (injected so tests can use a fixed seed)
     */
    public ComputerPlayer(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * Checks whether a typed name means "let the computer play".
     * "computer", "COMPUTER" and " Computer " all count.
     *
     * @param name entered player name (may be null)
     * @return true if the name, ignoring case and surrounding spaces, is "Computer"
     */
    public static boolean isComputer(String name) {
        return name != null && NAME.equalsIgnoreCase(name.trim());
    }

    /**
     * The statistically best guess.
     *
     * <p>WALKTHROUGH - where 53/5 comes from: a deck has 4 cards of the target
     * rank and 48 others. Those 4 matching cards split the 48 others into 5
     * "gaps" (before the 1st, between 1st and 2nd, ..., after the 4th).
     * On average each gap holds 48 / 5 = 9.6 non-matching cards. So the k-th
     * match is expected at position k x (9.6 + 1) = k x 53 / 5.
     * <ul>
     *   <li>2 matches -> 21.2 -> guess 21</li>
     *   <li>3 matches -> 31.8 -> guess 32</li>
     *   <li>4 matches -> 42.4 -> guess 42</li>
     * </ul>
     *
     * @param matches matches required
     * @return the guess, clamped to the legal range [matches, 52]
     */
    public static int calculateGuess(int matches) {
        int g = (int) Math.round(matches * 53.0 / 5.0);
        // Clamp: make sure the result is never below the minimum or above 52.
        return Math.max(matches, Math.min(Deck.SIZE, g));
    }

    /**
     * Chooses a complete turn setup with no user input.
     *
     * @param name the player's name (used as given, trimmed)
     * @return a valid {@link TurnSetup}
     */
    public TurnSetup chooseSetup(String name) {
        // nextInt(3) gives 0, 1 or 2 -> add 2 -> 2, 3 or 4 matches.
        int matches = TurnSetup.MIN_MATCHES
                + random.nextInt(TurnSetup.MAX_MATCHES - TurnSetup.MIN_MATCHES + 1);
        // Pick any of the 13 ranks at random.
        Rank[] ranks = Rank.values();
        Rank rank = ranks[random.nextInt(ranks.length)];
        // TurnSetup validates everything, just like for a human player.
        return new TurnSetup(name, rank, matches, calculateGuess(matches));
    }
}
