package rankmatch.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import rankmatch.model.Card;
import rankmatch.model.Deck;
import rankmatch.model.TurnResult;
import rankmatch.model.TurnSetup;

/**
 * Plays one turn: deals cards until the required number of matches is found.
 *
 * <p>WALKTHROUGH: This is the heart of the game rules (Levels 1-3). It contains
 * NO Scanner and NO System.out - pure logic only. That's what makes it easy to
 * unit test: the tests hand it a deck with a known order and check the result.
 */
public final class TurnEngine {

    /**
     * Deals from {@code deck} until {@code setup.getMatchesRequired()} cards of the target rank appear.
     *
     * @param setup    validated turn inputs
     * @param deck     deck to deal from (should be freshly shuffled)
     * @param observer notified after every card (may be null for "no output")
     * @return the full record of the turn
     * @throws IllegalStateException if the deck runs out before enough matches are found
     */
    public TurnResult play(TurnSetup setup, Deck deck, TurnObserver observer) {
        Objects.requireNonNull(setup, "setup");
        Objects.requireNonNull(deck, "deck");
        // If nobody is listening, use the "do nothing" observer so we never call a null.
        TurnObserver obs = observer == null ? TurnObserver.NONE : observer;

        List<Card> dealt = new ArrayList<>();          // every card dealt this turn
        List<Integer> matchPositions = new ArrayList<>(); // where each match happened
        int matches = 0;                                // running match count

        // Main game loop: keep dealing until we've found enough matching cards.
        while (matches < setup.getMatchesRequired()) {
            // Safety net. With a real 52-card deck this can't happen (there are
            // always 4 of each rank, and we need at most 4), but it protects
            // against a broken or custom deck causing an endless/crashing loop.
            if (deck.remaining() == 0) {
                throw new IllegalStateException("Deck exhausted before required matches were found");
            }
            Card card = deck.deal();
            dealt.add(card);

            // Is this card the rank the player is looking for?
            boolean isMatch = card.getRank() == setup.getTargetRank();
            if (isMatch) {
                matches++;
                matchPositions.add(dealt.size()); // record the milestone (1-based card number)
            }
            // Tell the UI (or test) about this card so it can show commentary.
            obs.onCardDealt(dealt.size(), card, isMatch, matches, setup.getMatchesRequired());
        }

        // Loop finished = all matches found. dealt.size() is the number of cards it took.
        double score = ScoreCalculator.calculate(setup.getGuess(), dealt.size(), setup.getMatchesRequired());
        return new TurnResult(setup, dealt, matchPositions, score);
    }
}
