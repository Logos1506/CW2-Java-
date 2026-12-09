package rankmatch.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Immutable record of a completed turn. */
public final class TurnResult {
    private final TurnSetup setup;
    private final List<Card> dealtCards;
    private final List<Integer> matchPositions;
    private final double score;

    /**
     * @param matchPositions 1-based positions in {@code dealtCards} where a match
     *                       occurred
     */
    public TurnResult(TurnSetup setup, List<Card> dealtCards, List<Integer> matchPositions, double score) {
        this.setup = Objects.requireNonNull(setup, "setup");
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

    public List<Integer> getMatchPositions() {
        return matchPositions;
    }

    public int getCardsDealt() {
        return dealtCards.size();
    }

    public double getScore() {
        return score;
    }
}
