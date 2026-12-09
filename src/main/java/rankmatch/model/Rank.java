package rankmatch.model;

import java.util.Optional;

/**
 * The thirteen card ranks: A, 2-10, J, Q, K.
 *
 * <p>WALKTHROUGH: Like {@link Suit}, this is an enum so only valid ranks can exist.
 * Each rank stores two pieces of text:
 * <ul>
 *   <li>a short <b>symbol</b> - what the player types in ("A", "10", "K")</li>
 *   <li>a long <b>display name</b> - what we print ("Ace", "10", "King")</li>
 * </ul>
 */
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

    /** @return short symbol, e.g. "A", "10", "K" */
    public String getSymbol() {
        return symbol;
    }

    /** @return long name, e.g. "Ace", "King", "7" */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Converts what the user typed into a Rank.
     *
     * <p>WALKTHROUGH: This returns an {@link Optional} instead of throwing an
     * exception or returning null. Optional forces the caller to handle the
     * "invalid input" case explicitly - the console code checks isPresent()
     * and re-prompts the user if the rank was not recognised.
     *
     * @param text user text such as "a", "10" or "k"
     * @return the rank, or empty if the text is null or not a valid symbol
     */
    public static Optional<Rank> fromSymbol(String text) {
        if (text == null) {               // defensive: never crash on null input
            return Optional.empty();
        }
        String t = text.trim();           // ignore accidental spaces, e.g. " k "
        for (Rank r : values()) {         // values() = all 13 ranks, in order
            if (r.symbol.equalsIgnoreCase(t)) { // case-insensitive, so "k" == "K"
                return Optional.of(r);
            }
        }
        return Optional.empty();          // nothing matched -> invalid rank
    }
}
