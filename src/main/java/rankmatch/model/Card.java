package rankmatch.model;

import java.util.Objects;

/**
 * An immutable playing card made of a {@link Rank} and a {@link Suit}.
 *
 * <p>WALKTHROUGH: This is the most basic building block of the game.
 * A card is just a pair of two enums: a rank (A, 2..10, J, Q, K) and a suit
 * (Clubs, Diamonds, Hearts, Spades). Because both are enums, it is impossible
 * to create an invalid card such as "the 14 of Stars".
 */
public final class Card { // 'final' = nobody can subclass Card and change its behaviour
    // Both fields are 'private final': they are hidden from other classes
    // (encapsulation) and can never change after the card is created (immutability).
    // Immutable objects are safe to share - a dealt card can't be altered later.
    private final Rank rank;
    private final Suit suit;

    /**
     * Creates a card.
     *
     * @param rank the rank, never null
     * @param suit the suit, never null
     */
    public Card(Rank rank, Suit suit) {
        // Defensive programming: fail fast with a clear message if someone
        // passes null, instead of crashing later in a confusing place.
        this.rank = Objects.requireNonNull(rank, "rank");
        this.suit = Objects.requireNonNull(suit, "suit");
    }

    // Simple getters - there are no setters, which is what makes the class immutable.
    public Rank getRank() {
        return rank;
    }

    public Suit getSuit() {
        return suit;
    }

    /**
     * Two cards are equal when they have the same rank AND the same suit.
     * This matters for the tests: we put cards in a HashSet to prove that
     * a deck contains 52 UNIQUE cards, and HashSet relies on equals/hashCode.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {             // same object in memory -> definitely equal
            return true;
        }
        if (!(o instanceof Card)) {  // null or a different type -> not equal
            return false;
        }
        Card c = (Card) o;
        // Enums can safely be compared with == because each value exists only once.
        return rank == c.rank && suit == c.suit;
    }

    /** Must be overridden together with equals so HashSet/HashMap work correctly. */
    @Override
    public int hashCode() {
        return Objects.hash(rank, suit);
    }

    /** Human-readable text used when we print each dealt card, e.g. "King of Spades". */
    @Override
    public String toString() {
        return rank.getDisplayName() + " of " + suit.getDisplayName();
    }
}
