package rankmatch.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Ordered recording of every turn in one game, used for step-by-step replay.
 *
 * <p>WALKTHROUGH (Level 8): During a game, each finished {@link TurnResult} is
 * added here. Because each TurnResult already holds the inputs, every dealt
 * card, the match milestones and the score, the replay screen can re-run the
 * whole game card by card WITHOUT re-shuffling - it shows exactly what happened.
 */
public final class GameReplay {
    // ArrayList keeps the turns in the order they were played.
    private final List<TurnResult> turns = new ArrayList<>();

    /** Appends a completed turn. */
    public void addTurn(TurnResult result) {
        turns.add(Objects.requireNonNull(result, "result"));
    }

    /** @return read-only list of turns in play order (callers can't modify the recording) */
    public List<TurnResult> getTurns() {
        return Collections.unmodifiableList(turns);
    }

    public boolean isEmpty() {
        return turns.isEmpty();
    }
}
