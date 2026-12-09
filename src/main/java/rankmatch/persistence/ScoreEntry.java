package rankmatch.persistence;

/** One row of a high-score table. */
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
