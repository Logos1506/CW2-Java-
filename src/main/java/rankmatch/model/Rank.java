package rankmatch.model;

import java.util.Optional;

/** The thirteen card ranks: A, 2-10, J, Q, K. */
public enum Rank {
    ACE("A", "Ace"),
    TWO("2", "2"),
    THREE("3", "3"),
    FOUR("4", "4"),
    FIVE("5", "5"),
    SIX("6", "6"),
    SEVEN("7", "7"),
    EIGHT("8", "8"),
    NINE("9", "9"),
    TEN("10", "10"),
    JACK("J", "Jack"),
    QUEEN("Q", "Queen"),
    KING("K", "King");

    private final String symbol;
    private final String displayName;

    Rank(String symbol, String displayName) {
        this.symbol = symbol;
        this.displayName = displayName;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Parses a rank symbol such as "a", "10" or "K" (case-insensitive).
     *
     * @return the rank, or empty if the text is not a valid symbol
     */
    public static Optional<Rank> fromSymbol(String text) {
        if (text == null) {
            return Optional.empty();
        }
        String t = text.trim();
        for (Rank r : values()) {
            if (r.symbol.equalsIgnoreCase(t)) {
                return Optional.of(r);
            }
        }
        return Optional.empty();
    }
}
