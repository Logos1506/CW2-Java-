package rankmatch.model;

/**
 * The four suits of a standard playing-card deck.
 *
 * <p>WALKTHROUGH: I used an enum rather than Strings or ints because an enum
 * gives a fixed, type-safe set of values. The compiler simply won't let you
 * create a fifth suit, so a whole class of bugs disappears.
 */
public enum Suit {
    // Each constant passes its display name to the constructor below.
    CLUBS("Clubs"),
    DIAMONDS("Diamonds"),
    HEARTS("Hearts"),
    SPADES("Spades");

    // Every enum constant carries its own nice name for printing.
    private final String displayName;

    // Enum constructors are always private - only the constants above can call it.
    Suit(String displayName) {
        this.displayName = displayName;
    }

    /** @return human-readable suit name, e.g. "Hearts" */
    public String getDisplayName() {
        return displayName;
    }
}
