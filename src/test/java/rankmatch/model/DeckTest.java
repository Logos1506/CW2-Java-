package rankmatch.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * WALKTHROUGH: Tests for the Deck ADT (plus Rank parsing and TurnSetup validation).
 *
 * The key idea: putting cards in a HashSet removes duplicates, so if the set
 * still has 52 elements, the deck has 52 UNIQUE cards. Seeded Random objects
 * (new Random(seed)) make each shuffle repeatable, so the tests always behave the same.
 */
class DeckTest {

    // A fresh deck must contain exactly 52 different cards.
    @Test
    void standardDeckHas52UniqueCards() {
        Deck d = Deck.standard();
        assertEquals(52, d.remaining());
        assertEquals(52, new HashSet<>(d.asList()).size());
    }

    // Shuffling must only REORDER the cards: across 50 different shuffles we check
    // there are still 52 unique cards and exactly 4 of every rank (none lost or duplicated).
    @Test
    void shuffledDeckStillHas52UniqueCardsAndFourOfEachRank() {
        for (int seed = 0; seed < 50; seed++) {
            Deck d = Deck.shuffled(new Random(seed));
            Set<Card> unique = new HashSet<>(d.asList());
            assertEquals(52, unique.size());
            for (Rank r : Rank.values()) {
                assertEquals(4, d.asList().stream().filter(c -> c.getRank() == r).count());
            }
        }
    }

    @Test
    void shuffleActuallyReorders() {
        List<Card> ordered = Deck.standard().asList();
        assertNotEquals(ordered, Deck.shuffled(new Random(1)).asList());
    }

    @Test
    void differentSeedsGiveDifferentOrders() {
        assertNotEquals(Deck.shuffled(new Random(1)).asList(), Deck.shuffled(new Random(2)).asList());
    }

    // Edge case: deal the whole deck, then try one more - it must fail cleanly.
    @Test
    void dealingAll52ThenOneMoreThrows() {
        Deck d = Deck.shuffled(new Random(3));
        List<Card> dealt = new ArrayList<>();
        for (int i = 0; i < 52; i++) {
            dealt.add(d.deal());
        }
        assertEquals(0, d.remaining());
        assertEquals(52, new HashSet<>(dealt).size());
        assertThrows(NoSuchElementException.class, d::deal);
    }

    @Test
    void shuffleResetsDealingPosition() {
        Deck d = Deck.standard();
        d.deal();
        d.shuffle(new Random(5));
        assertEquals(52, d.remaining());
    }

    @Test
    void nullRandomRejected() {
        assertThrows(NullPointerException.class, () -> Deck.standard().shuffle(null));
    }

    @Test
    void rankParsingIsCaseInsensitiveAndSafe() {
        assertEquals(Rank.ACE, Rank.fromSymbol(" a ").get());
        assertEquals(Rank.TEN, Rank.fromSymbol("10").get());
        assertEquals(Rank.KING, Rank.fromSymbol("k").get());
        assertTrue(Rank.fromSymbol("1").isEmpty());
        assertTrue(Rank.fromSymbol("").isEmpty());
        assertTrue(Rank.fromSymbol(null).isEmpty());
        assertTrue(Rank.fromSymbol("11").isEmpty());
    }

    // Boundary testing: the exact limits (2 matches/guess 2, 4 matches/guess 52) are
    // accepted, and one step outside each limit is rejected.
    @Test
    void turnSetupValidatesBoundaries() {
        assertDoesNotThrow(() -> new TurnSetup("A", Rank.ACE, 2, 2));
        assertDoesNotThrow(() -> new TurnSetup("A", Rank.ACE, 4, 52));
        assertThrows(IllegalArgumentException.class, () -> new TurnSetup("A", Rank.ACE, 1, 5));
        assertThrows(IllegalArgumentException.class, () -> new TurnSetup("A", Rank.ACE, 5, 10));
        assertThrows(IllegalArgumentException.class, () -> new TurnSetup("A", Rank.ACE, 3, 2));
        assertThrows(IllegalArgumentException.class, () -> new TurnSetup("A", Rank.ACE, 2, 53));
        assertThrows(IllegalArgumentException.class, () -> new TurnSetup("  ", Rank.ACE, 2, 10));
        assertThrows(IllegalArgumentException.class, () -> new TurnSetup(null, Rank.ACE, 2, 10));
    }
}
