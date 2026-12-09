package rankmatch.persistence;

/**
 * Immutable high-score table row: one player's name and their score.
 *
 * <p>WALKTHROUGH: Each line in a high-score file (e.g. "Alice,4.0") is loaded
 * into one of these objects. Fields are final, so entries can't be edited
 * once created.
 */
public final class ScoreEntry {
    private final String name;
    private final double score;

    public ScoreEntry(String name, double score) {
        this.name = name;
        this.score = score;
    }

    public String getName() {
        return name;
    }

    public double getScore() {
        return score;
    }
}
