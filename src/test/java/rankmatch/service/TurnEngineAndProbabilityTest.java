package rankmatch.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import rankmatch.model.Card;
import rankmatch.model.Deck;
import rankmatch.model.Rank;
import rankmatch.model.Suit;
import rankmatch.model.TurnResult;
import rankmatch.model.TurnSetup;

/**
 * WALKTHROUGH: Tests the dealing loop and the probability maths.
 * Deck.fromCards(...) builds a deck in an exact order, so we know precisely when
 * the matches will appear and can check the engine stops at the right card.
 * The simulation test plays 20,000 turns and checks the real average lands
 * close to the theoretical average - proving the maths and the code agree.
 */
class TurnEngineAndProbabilityTest {
    private final TurnEngine engine = new TurnEngine();
    private final ProbabilityService prob = new ProbabilityService();

    private static Card c(Rank r) {
        return new Card(r, Suit.SPADES);
    }

    @Test
    void stopsExactlyAtRequiredMatchesAndRecordsMilestones() {
        Deck deck = Deck.fromCards(List.of(c(Rank.TWO), c(Rank.ACE), c(Rank.THREE), c(Rank.ACE),
                c(Rank.ACE), c(Rank.FIVE)));
        List<Integer> seen = new ArrayList<>();
        TurnResult r = engine.play(new TurnSetup("P", Rank.ACE, 3, 4), deck,
                (pos, card, m, soFar, need) -> seen.add(soFar));
        assertEquals(5, r.getCardsDealt());
        assertEquals(List.of(2, 4, 5), r.getMatchPositions());
        assertEquals(List.of(0, 1, 1, 2, 3), seen);
        assertEquals(ScoreCalculator.calculate(4, 5, 3), r.getScore(), 1e-9);
        assertEquals(1, deck.remaining());
    }

    @Test
    void worstCaseNeedsAll52Cards() {
        List<Card> cards = new ArrayList<>();
        for (Card x : Deck.standard().asList()) {
            if (x.getRank() != Rank.KING) {
                cards.add(x);
            }
        }
        for (Suit s : Suit.values()) {
            cards.add(new Card(Rank.KING, s));
        }
        TurnResult r = engine.play(new TurnSetup("P", Rank.KING, 4, 52), Deck.fromCards(cards), null);
        assertEquals(52, r.getCardsDealt());
        assertEquals(0.0, r.getScore(), 1e-9);
    }

    @Test
    void bestCaseTwoCards() {
        Deck deck = Deck.fromCards(List.of(c(Rank.QUEEN), c(Rank.QUEEN), c(Rank.TWO)));
        TurnResult r = engine.play(new TurnSetup("P", Rank.QUEEN, 2, 2), deck, null);
        assertEquals(2, r.getCardsDealt());
        assertEquals(0.0, r.getScore(), 1e-9);
    }

    @Test
    void exhaustedDeckThrows() {
        Deck deck = Deck.fromCards(List.of(c(Rank.TWO)));
        assertThrows(IllegalStateException.class,
                () -> engine.play(new TurnSetup("P", Rank.ACE, 2, 5), deck, null));
    }

    @Test
    void randomShuffledDecksAlwaysTerminateWithRequiredMatches() {
        Random rnd = new Random(7);
        for (int i = 0; i < 500; i++) {
            int k = 2 + rnd.nextInt(3);
            Rank rank = Rank.values()[rnd.nextInt(13)];
            TurnResult r = engine.play(new TurnSetup("P", rank, k, k), Deck.shuffled(rnd), null);
            assertEquals(k, r.getMatchPositions().size());
            assertTrue(r.getCardsDealt() >= k && r.getCardsDealt() <= 52);
            assertEquals(r.getCardsDealt(), (int) r.getMatchPositions().get(k - 1));
        }
    }

    @Test
    void expectedValueMatchesFormula() {
        assertEquals(21.2, prob.expectedCards(2), 1e-9);
        assertEquals(31.8, prob.expectedCards(3), 1e-9);
        assertEquals(42.4, prob.expectedCards(4), 1e-9);
    }

    @Test
    void cdfBoundaryAndMonotonic() {
        for (int k = 1; k <= 4; k++) {
            assertEquals(0.0, prob.probabilityWithin(k, k - 1), 1e-12);
            assertEquals(1.0, prob.probabilityWithin(k, 52), 1e-9);
            double prev = 0;
            for (int n = 0; n <= 52; n++) {
                double p = prob.probabilityWithin(k, n);
                assertTrue(p >= prev - 1e-12 && p <= 1.0);
                prev = p;
            }
        }
        // P(first two cards both aces) = 4/52 * 3/51
        assertEquals(12.0 / 2652.0, prob.probabilityWithin(2, 2), 1e-9);
    }

    @Test
    void simulationAgreesWithTheoreticalMean() {
        Random rnd = new Random(99);
        int trials = 20000;
        double sum = 0;
        for (int i = 0; i < trials; i++) {
            sum += engine.play(new TurnSetup("P", Rank.SEVEN, 3, 3), Deck.shuffled(rnd), null).getCardsDealt();
        }
        assertEquals(prob.expectedCards(3), sum / trials, 0.5);
    }

    @Test
    void invalidArgumentsAndTextOutput() {
        assertThrows(IllegalArgumentException.class, () -> prob.expectedCards(0));
        assertThrows(IllegalArgumentException.class, () -> prob.expectedCards(5));
        assertThrows(IllegalArgumentException.class, () -> prob.probabilityWithin(2, 53));
        assertTrue(prob.hint(2).contains("21.2"));
        assertTrue(prob.analyse(2, 2).contains("Lucky"));
        assertTrue(prob.analyse(2, 52).contains("Unlucky"));
    }
}
