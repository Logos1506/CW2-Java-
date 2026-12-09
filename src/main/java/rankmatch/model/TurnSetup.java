package rankmatch.model;

import java.util.Objects;

/**
 * Validated, immutable inputs for one player's turn.
 *
 * <p>WALKTHROUGH: This class bundles together the four things a player chooses
 * at the start of their turn: their name, the target rank, how many matches
 * they need (2, 3 or 4), and their guess of how many cards it will take.
 *
 * <p>All the validation rules live in the constructor. That means if you have a
 * TurnSetup object at all, you KNOW it's valid - the rest of the program never
 * has to re-check these values. This is called "making invalid states
 * unrepresentable".
 */
public final class TurnSetup {
    /** Fewest matches a turn may require. */
    public static final int MIN_MATCHES = 2;
    /** Most matches a turn may require (there are only 4 cards of each rank). */
    public static final int MAX_MATCHES = 4;

    private final String playerName;
    private final Rank targetRank;
    private final int matchesRequired;
    private final int guess;

    /**
     * @param playerName      non-blank player name
     * @param targetRank      rank to look for
     * @param matchesRequired 2, 3 or 4
     * @param guess           predicted cards dealt, from {@code matchesRequired} to 52
     * @throws IllegalArgumentException if any value is invalid
     */
    public TurnSetup(String playerName, Rank targetRank, int matchesRequired, int guess) {
        // Rule 1: the name can't be missing or just spaces.
        if (playerName == null || playerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Player name must not be blank");
        }
        // Rule 2: a target rank must be given.
        this.targetRank = Objects.requireNonNull(targetRank, "targetRank");
        // Rule 3: matches must be 2, 3 or 4.
        if (matchesRequired < MIN_MATCHES || matchesRequired > MAX_MATCHES) {
            throw new IllegalArgumentException(
                    "Matches required must be " + MIN_MATCHES + "-" + MAX_MATCHES);
        }
        // Rule 4: the guess must be physically possible.
        // - The minimum is the match count itself: to find 3 Kings you need
        //   at least 3 cards (if the first three cards are all Kings).
        // - The maximum is 52 because that's the whole deck.
        if (guess < matchesRequired || guess > Deck.SIZE) {
            throw new IllegalArgumentException(
                    "Guess must be between " + matchesRequired + " and " + Deck.SIZE);
        }
        this.playerName = playerName.trim();
        this.matchesRequired = matchesRequired;
        this.guess = guess;
    }

    // Getters only - no setters, so a setup can't be changed once the turn starts.
    public String getPlayerName() {
        return playerName;
    }

    public Rank getTargetRank() {
        return targetRank;
    }

    public int getMatchesRequired() {
        return matchesRequired;
    }

    public int getGuess() {
        return guess;
    }
}
