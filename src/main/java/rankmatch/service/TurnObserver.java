package rankmatch.service;

import rankmatch.model.Card;

/**
 * Callback notified as each card is dealt during a turn.
 *
 * <p>WALKTHROUGH: This is the Observer pattern. The {@link TurnEngine} deals the
 * cards but does NOT print anything itself - it just "announces" each card to
 * whoever is listening. The console UI listens and prints commentary; the
 * tests listen and record the values; and code that wants no output can
 * use {@link #NONE}.
 *
 * <p>This keeps game logic and screen output separate (Single Responsibility
 * Principle), and lets us swap in a different UI without touching the engine.
 *
 * <p>{@code @FunctionalInterface} means it has exactly one method, so we can
 * pass a lambda like {@code (pos, card, isMatch, soFar, needed) -> ...}.
 */
@FunctionalInterface
public interface TurnObserver {

    /**
     * Called once for every card dealt.
     *
     * @param position        1-based position of the card in the deal
     * @param card            the card dealt
     * @param isMatch         whether it matches the target rank
     * @param matchesSoFar    running match count including this card
     * @param matchesRequired matches needed to finish
     */
    void onCardDealt(int position, Card card, boolean isMatch, int matchesSoFar, int matchesRequired);

    /** An observer that ignores everything - handy when no output is wanted (Null Object pattern). */
    TurnObserver NONE = (p, c, m, s, r) -> { };
}
