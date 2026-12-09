package rankmatch.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Random;

/**
 * A deck of cards dealt from the top, one at a time.
 * A standard deck holds 52 unique cards (13 ranks x 4 suits).
 *
 * <p>WALKTHROUGH: This is the Deck "Abstract Data Type". Other classes don't
 * know or care that it's backed by an ArrayList - they just call
 * {@link #deal()}, {@link #shuffle(Random)} and {@link #remaining()}.
 * Hiding the internal data structure like this is encapsulation.
 *
 * <p>Design choice: instead of removing cards from the list when dealing
 * (which is slow for an ArrayList because everything shifts down), we keep an
 * index {@code next} that points at the next card to deal. Dealing is then O(1).
 */
public final class Deck {
    /** Number of cards in a standard deck: 13 ranks x 4 suits = 52. */
    public static final int SIZE = Rank.values().length * Suit.values().length;

    // The cards, in dealing order. Index 0 is the top of the deck.
    private final List<Card> cards;
    // Position of the next card to be dealt (0 = nothing dealt yet).
    private int next;

    // The constructor is private: decks are created through the static
    // "factory methods" below (standard / shuffled / fromCards), which have
    // descriptive names and make the intent of the caller obvious.
    private Deck(List<Card> cards) {
        this.cards = cards;
        this.next = 0;
    }

    /**
     * Builds a brand-new deck in a fixed order (all Clubs, then Diamonds, ...).
     * Two nested loops = every suit combined with every rank = 52 cards.
     *
     * @return a new, ordered (unshuffled) standard 52-card deck
     */
    public static Deck standard() {
        List<Card> list = new ArrayList<>(SIZE); // pre-size the list to 52
        for (Suit s : Suit.values()) {
            for (Rank r : Rank.values()) {
                list.add(new Card(r, s));
            }
        }
        return new Deck(list);
    }

    /**
     * Creates a standard deck and shuffles it. The game calls this once for
     * EVERY player's turn, so each player gets a completely fresh deck.
     *
     * <p>The Random object is passed in (dependency injection) rather than
     * created here. In the real game it's a normal random generator; in the
     * tests we pass a "seeded" Random so the shuffle is repeatable.
     *
     * @param random source of randomness (inject a seeded one for tests)
     * @return a freshly shuffled 52-card deck
     */
    public static Deck shuffled(Random random) {
        Deck d = standard();
        d.shuffle(random);
        return d;
    }

    /**
     * Creates a deck that deals the given cards in the given order.
     * Used by the tests to set up exact scenarios (e.g. "the two Queens come first").
     *
     * @param ordered cards in dealing order
     * @return a deck dealing exactly those cards
     */
    public static Deck fromCards(List<Card> ordered) {
        // Copy the list so later changes to the caller's list can't affect this deck.
        return new Deck(new ArrayList<>(Objects.requireNonNull(ordered, "ordered")));
    }

    /**
     * Shuffles the deck using the Fisher-Yates algorithm and resets dealing to the top.
     *
     * <p>WALKTHROUGH - how Fisher-Yates works:
     * <ol>
     *   <li>Start at the LAST position of the list (i = 51).</li>
     *   <li>Pick a random position j between 0 and i (inclusive).</li>
     *   <li>Swap the cards at i and j. Position i is now final.</li>
     *   <li>Move i one step towards the front and repeat until i = 1.</li>
     * </ol>
     * It runs in O(n) time and gives every one of the 52! possible orderings
     * an exactly equal chance, so the shuffle is fair (unbiased).
     *
     * @param random source of randomness
     */
    public void shuffle(Random random) {
        Objects.requireNonNull(random, "random");
        for (int i = cards.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1); // random index in [0, i]
            Collections.swap(cards, i, j);
        }
        next = 0; // a freshly shuffled deck starts dealing from the top again
    }

    /**
     * Deals the top card.
     *
     * @return the next card
     * @throws NoSuchElementException if the deck is empty
     */
    public Card deal() {
        // Defensive check: dealing from an empty deck is a programming error,
        // so we throw a clear exception rather than an IndexOutOfBounds crash.
        if (next >= cards.size()) {
            throw new NoSuchElementException("The deck is empty");
        }
        return cards.get(next++); // return the current card, THEN move the pointer on
    }

    /** @return number of cards not yet dealt */
    public int remaining() {
        return cards.size() - next;
    }

    /**
     * @return read-only view of all cards in current deck order
     *         (unmodifiable, so callers can look but can't tamper with the deck)
     */
    public List<Card> asList() {
        return Collections.unmodifiableList(cards);
    }
}
