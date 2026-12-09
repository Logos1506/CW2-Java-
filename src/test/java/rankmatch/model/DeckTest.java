package rankmatch.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DeckTest {

    @Test
    void standardDeckHas52UniqueCards() {
        Deck d = Deck.standard();
        assertEquals(52, d.remaining());
        assertEquals(52, new HashSet<>(d.asList()).size());
    }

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
