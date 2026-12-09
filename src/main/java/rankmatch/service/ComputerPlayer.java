package rankmatch.service;

import java.util.Objects;
import java.util.Random;
import rankmatch.model.Deck;
import rankmatch.model.Rank;
import rankmatch.model.TurnSetup;

/** Automated player used when a player is named "Computer". */
public final class ComputerPlayer {
    public static final String NAME = "Computer";

    private final Random random;

    public ComputerPlayer(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * @return true if the name is "Computer", ignoring case and surrounding spaces
     */
    public static boolean isComputer(String name) {
        return name != null && NAME.equalsIgnoreCase(name.trim());
    }

    /**
     * Expected-value guess: the k-th of 4 matching cards in a 52-card deck is
     * expected at position k * 53 / 5. Result is clamped to [matches, 52].
     */
    public static int calculateGuess(int matches) {
        int g = (int) Math.round(matches * 53.0 / 5.0);
        return Math.max(matches, Math.min(Deck.SIZE, g));
    }

    /** Picks a random rank and match count, with the expected-value guess. */
    public TurnSetup chooseSetup(String name) {
        int matches = TurnSetup.MIN_MATCHES
                + random.nextInt(TurnSetup.MAX_MATCHES - TurnSetup.MIN_MATCHES + 1);
        Rank[] ranks = Rank.values();
        Rank rank = ranks[random.nextInt(ranks.length)];
        return new TurnSetup(name, rank, matches, calculateGuess(matches));
    }
}
