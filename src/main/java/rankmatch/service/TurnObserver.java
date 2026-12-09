package rankmatch.service;

import rankmatch.model.Card;

/** Notified by {@link TurnEngine} after each card is dealt. */
@FunctionalInterface
public interface TurnObserver {

    /**
     * @param position     1-based position of the card in the deal
     * @param matchesSoFar running match count including this card
     */
    void onCardDealt(int position, Card card, boolean isMatch, int matchesSoFar, int matchesRequired);

    /** Observer that ignores all events. */
    TurnObserver NONE = (p, c, m, s, r) -> {
    };
}
