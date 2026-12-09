package rankmatch.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Random;

/** A deck of cards dealt one at a time from the top. */
public final class Deck {
    public static final int SIZE = Rank.values().length * Suit.values().length;

    private final List<Card> cards;
    private int next;

    private Deck(List<Card> cards) {
        this.cards = cards;
        this.next = 0;
    }

    /** @return a new, unshuffled 52-card deck */
    public static Deck standard() {
        List<Card> list = new ArrayList<>(SIZE);
        for (Suit s : Suit.values()) {
            for (Rank r : Rank.values()) {
                list.add(new Card(r, s));
            }
        }
        return new Deck(list);
    }

    /** @return a new 52-card deck shuffled with the given random source */
    public static Deck shuffled(Random random) {
        Deck d = standard();
        d.shuffle(random);
        return d;
    }

    /** @return a deck that deals exactly the given cards in order */
    public static Deck fromCards(List<Card> ordered) {
        return new Deck(new ArrayList<>(Objects.requireNonNull(ordered, "ordered")));
    }

    /** Fisher-Yates shuffle; also resets dealing to the top of the deck. */
    public void shuffle(Random random) {
        Objects.requireNonNull(random, "random");
        for (int i = cards.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Collections.swap(cards, i, j);
        }
        next = 0;
    }

    /**
     * @return the next card
     * @throws NoSuchElementException if the deck is empty
     */
    public Card deal() {
        if (next >= cards.size()) {
            throw new NoSuchElementException("The deck is empty");
        }
        return cards.get(next++);
    }

    public int remaining() {
        return cards.size() - next;
    }

    /** @return a read-only view of the cards in their current order */
    public List<Card> asList() {
        return Collections.unmodifiableList(cards);
    }
}
