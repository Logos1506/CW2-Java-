package rankmatch.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import rankmatch.model.Card;
import rankmatch.model.Deck;
import rankmatch.model.TurnResult;
import rankmatch.model.TurnSetup;

/**
 * Plays a single turn: deals cards until the required number of matches is
 * found.
 */
public final class TurnEngine {

    /**
     * @param observer notified after every card; may be null
     * @throws IllegalStateException if the deck runs out before enough matches are
     *                               found
     */
    public TurnResult play(TurnSetup setup, Deck deck, TurnObserver observer) {
        Objects.requireNonNull(setup, "setup");
        Objects.requireNonNull(deck, "deck");
        TurnObserver obs = observer == null ? TurnObserver.NONE : observer;

        List<Card> dealt = new ArrayList<>();
        List<Integer> matchPositions = new ArrayList<>();
        int matches = 0;
        while (matches < setup.getMatchesRequired()) {
            if (deck.remaining() == 0) {
                throw new IllegalStateException("Deck exhausted before required matches were found");
            }
            Card card = deck.deal();
            dealt.add(card);
            boolean isMatch = card.getRank() == setup.getTargetRank();
            if (isMatch) {
                matches++;
                matchPositions.add(dealt.size());
            }
            obs.onCardDealt(dealt.size(), card, isMatch, matches, setup.getMatchesRequired());
        }
        double score = ScoreCalculator.calculate(setup.getGuess(), dealt.size(), setup.getMatchesRequired());
        return new TurnResult(setup, dealt, matchPositions, score);
    }
}
