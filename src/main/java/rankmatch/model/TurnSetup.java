package rankmatch.model;

import java.util.Objects;

/** Validated inputs for one player's turn. */
public final class TurnSetup {
    public static final int MIN_MATCHES = 2;
    public static final int MAX_MATCHES = 4;

    private final String playerName;
    private final Rank targetRank;
    private final int matchesRequired;
    private final int guess;

    /**
     * @throws IllegalArgumentException if the name is blank, matches is not 2-4,
     *                                  or the guess is outside [matchesRequired,
     *                                  52]
     */
    public TurnSetup(String playerName, Rank targetRank, int matchesRequired, int guess) {
        if (playerName == null || playerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Player name must not be blank");
        }
        this.targetRank = Objects.requireNonNull(targetRank, "targetRank");
        if (matchesRequired < MIN_MATCHES || matchesRequired > MAX_MATCHES) {
            throw new IllegalArgumentException(
                    "Matches required must be " + MIN_MATCHES + "-" + MAX_MATCHES);
        }
        // At least one card is needed per match, and the deck only holds 52.
        if (guess < matchesRequired || guess > Deck.SIZE) {
            throw new IllegalArgumentException(
                    "Guess must be between " + matchesRequired + " and " + Deck.SIZE);
        }
        this.playerName = playerName.trim();
        this.matchesRequired = matchesRequired;
        this.guess = guess;
    }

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
