package rankmatch.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable record of a completed turn: inputs, every dealt card, match milestones and score.
 *
 * <p>WALKTHROUGH: Once a turn finishes, everything about it is stored here.
 * This object serves three purposes:
 * <ol>
 *   <li>the round summary table reads the score from it,</li>
 *   <li>the high-score tables are filled from it,</li>
 *   <li>the replay feature (Level 8) re-shows every card from it.</li>
 * </ol>
 */
public final class TurnResult {
    private final TurnSetup setup;            // what the player chose
    private final List<Card> dealtCards;      // every card, in the order it was dealt
    private final List<Integer> matchPositions; // e.g. [7, 28] = matches at card 7 and card 28
    private final double score;               // final score, already rounded to 1 d.p.

    /**
     * @param setup          the turn inputs
     * @param dealtCards     all cards dealt, in order
     * @param matchPositions 1-based positions in {@code dealtCards} where a match occurred
     * @param score          final score (already rounded to 1 decimal place)
     */
    public TurnResult(TurnSetup setup, List<Card> dealtCards, List<Integer> matchPositions, double score) {
        this.setup = Objects.requireNonNull(setup, "setup");
        // "Defensive copy": we copy the lists, then wrap them as unmodifiable.
        // So even if the caller changes their original list afterwards, this
        // recorded turn stays exactly as it happened.
        this.dealtCards = Collections.unmodifiableList(new ArrayList<>(dealtCards));
        this.matchPositions = Collections.unmodifiableList(new ArrayList<>(matchPositions));
        this.score = score;
    }

    public TurnSetup getSetup() {
        return setup;
    }

    public List<Card> getDealtCards() {
        return dealtCards;
    }

    /** @return 1-based positions at which each match was found (the "milestones") */
    public List<Integer> getMatchPositions() {
        return matchPositions;
    }

    /** @return number of cards dealt in this turn (no need to store it separately) */
    public int getCardsDealt() {
        return dealtCards.size();
    }

    public double getScore() {
        return score;
    }
}
