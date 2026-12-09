package rankmatch.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** All turns of one game, in play order, for step-by-step replay. */
public final class GameReplay {
    private final List<TurnResult> turns = new ArrayList<>();

    public void addTurn(TurnResult result) {
        turns.add(Objects.requireNonNull(result, "result"));
    }

    public List<TurnResult> getTurns() {
        return Collections.unmodifiableList(turns);
    }

    public boolean isEmpty() {
        return turns.isEmpty();
    }
}
