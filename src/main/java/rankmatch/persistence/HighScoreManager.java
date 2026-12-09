package rankmatch.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import rankmatch.model.TurnSetup;

/**
 * Persistent high-score tables (Levels 5-6).
 *
 * <p>WALKTHROUGH: There are THREE separate tables, one each for 2, 3 and 4 matches,
 * because a 4-match game isn't comparable with a 2-match game.
 * <ul>
 *   <li><b>In memory</b>: a {@code Map<Integer, List<ScoreEntry>>} - the key is the
 *       match count (2, 3, 4) and the value is that table's list of entries.</li>
 *   <li><b>On disk</b>: one text file per table - {@code highscores_2.txt},
 *       {@code highscores_3.txt}, {@code highscores_4.txt} - with one
 *       {@code name,score} line per entry. Files survive program restarts.</li>
 * </ul>
 *
 * <p>Defensive programming: a missing file just means "no scores yet"; a corrupt
 * line is skipped; an unreadable file gives an empty table. In every case the
 * game keeps running and a warning is shown via {@link #getWarnings()}.
 */
public final class HighScoreManager {
    /** Number of entries shown for each table. */
    public static final int TOP_N = 5;
    /** Upper bound on stored entries per table, so the files can't grow forever. */
    static final int MAX_STORED = 100;
    /** Longest name we store. */
    static final int MAX_NAME = 20;

    private final Path directory;                                     // folder holding the files
    private final Map<Integer, List<ScoreEntry>> tables = new HashMap<>(); // 2/3/4 -> table
    private final List<String> warnings = new ArrayList<>();          // problems found while loading

    /**
     * Creates a manager and immediately loads any existing files.
     *
     * <p>The folder is passed in (dependency injection). The real game uses the
     * current folder; the tests use a temporary folder so they never touch
     * your real high scores.
     *
     * @param directory folder holding the score files (created on first save if missing)
     */
    public HighScoreManager(Path directory) {
        this.directory = directory;
        // Load each of the three tables: matches = 2, 3, 4.
        for (int m = TurnSetup.MIN_MATCHES; m <= TurnSetup.MAX_MATCHES; m++) {
            tables.put(m, load(m));
        }
    }

    /** @return path of the file backing the given table, e.g. ./highscores_3.txt */
    public Path fileFor(int matches) {
        checkMatches(matches);
        return directory.resolve("highscores_" + matches + ".txt");
    }

    /**
     * Adds a score to the right table, re-sorts it and saves it to disk.
     *
     * @return true if the score was saved to disk; false if writing failed
     *         (the score is still kept in memory for this session)
     */
    public synchronized boolean addScore(int matches, String name, double score) {
        checkMatches(matches);
        // Reject nonsense scores (NaN = "not a number", infinity, negatives).
        if (Double.isNaN(score) || Double.isInfinite(score) || score < 0) {
            throw new IllegalArgumentException("Invalid score: " + score);
        }
        List<ScoreEntry> table = tables.get(matches);
        table.add(new ScoreEntry(sanitise(name), score));
        sort(table); // keep the table in descending order at all times
        // Trim the lowest entries if we've gone over the storage limit.
        while (table.size() > MAX_STORED) {
            table.remove(table.size() - 1);
        }
        return save(matches, table);
    }

    /**
     * The "top 5" view shown to the player.
     * Because the table is always kept sorted, the top 5 are simply the first 5 entries.
     *
     * @return up to {@link #TOP_N} best entries, highest score first
     */
    public synchronized List<ScoreEntry> getTop(int matches) {
        checkMatches(matches);
        List<ScoreEntry> table = tables.get(matches);
        // Math.min handles tables with fewer than 5 entries.
        return Collections.unmodifiableList(
                new ArrayList<>(table.subList(0, Math.min(TOP_N, table.size()))));
    }

    /** @return every stored entry, highest score first */
    public synchronized List<ScoreEntry> getAll(int matches) {
        checkMatches(matches);
        return Collections.unmodifiableList(new ArrayList<>(tables.get(matches)));
    }

    /** @return messages about files that could not be read or lines that were skipped */
    public List<String> getWarnings() {
        return Collections.unmodifiableList(warnings);
    }

    /**
     * Reads one table from disk. Never throws - worst case returns an empty table.
     */
    private List<ScoreEntry> load(int matches) {
        List<ScoreEntry> table = new ArrayList<>();
        Path file = fileFor(matches);
        // First run of the game: the file doesn't exist yet. That's normal, not an error.
        if (!Files.exists(file)) {
            return table;
        }
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            int skipped = 0;
            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    continue; // ignore blank lines
                }
                ScoreEntry e = parseLine(line);
                if (e == null) {
                    skipped++; // corrupt line - count it, but carry on with the rest
                } else {
                    table.add(e);
                }
            }
            if (skipped > 0) {
                warnings.add(file.getFileName() + ": skipped " + skipped + " corrupted line(s).");
            }
        } catch (IOException | RuntimeException ex) {
            // The whole file is unreadable (e.g. binary garbage, no permission,
            // or a folder with the same name). Start with an empty table instead of crashing.
            warnings.add(file.getFileName() + ": could not be read (" + ex.getClass().getSimpleName()
                    + "); starting with an empty table.");
            table.clear();
        }
        sort(table); // the file might have been hand-edited out of order
        while (table.size() > MAX_STORED) {
            table.remove(table.size() - 1);
        }
        return table;
    }

    /**
     * Turns one file line like "Alice,4.0" into a ScoreEntry.
     *
     * @return the entry, or null if the line is corrupt in any way
     */
    static ScoreEntry parseLine(String line) {
        // Use the LAST comma, so the score is always the text after it.
        int idx = line.lastIndexOf(',');
        // No comma, nothing before it, or nothing after it -> corrupt.
        if (idx <= 0 || idx == line.length() - 1) {
            return null;
        }
        String name = line.substring(0, idx).trim();
        if (name.isEmpty()) {
            return null;
        }
        try {
            double score = Double.parseDouble(line.substring(idx + 1).trim());
            // A valid number, but not a valid score (e.g. "NaN" or "-4").
            if (Double.isNaN(score) || Double.isInfinite(score) || score < 0) {
                return null;
            }
            return new ScoreEntry(sanitise(name), score);
        } catch (NumberFormatException ex) {
            return null; // the score part wasn't a number, e.g. "Bob,abc"
        }
    }

    /**
     * Writes one table to disk.
     *
     * <p>WALKTHROUGH - "write to temp file, then rename": we write the new contents
     * to highscores_N.txt.tmp first, and only when that has fully succeeded do we
     * move it over the real file. If the program crashed half-way through writing,
     * the original file would still be intact - we never end up with half a file.
     *
     * @return true on success, false if anything went wrong (never throws)
     */
    private boolean save(int matches, List<ScoreEntry> table) {
        Path file = fileFor(matches);
        try {
            // Create the folder if it doesn't exist yet.
            if (directory != null && !Files.exists(directory)) {
                Files.createDirectories(directory);
            }
            // Convert each entry to a "name,score" line, score always with one decimal.
            List<String> lines = new ArrayList<>();
            for (ScoreEntry e : table) {
                lines.add(e.getName() + "," + String.format(Locale.ROOT, "%.1f", e.getScore()));
            }
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.write(tmp, lines, StandardCharsets.UTF_8);
            try {
                // ATOMIC_MOVE = the swap happens in one step, so it's all-or-nothing.
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicFailed) {
                // Some file systems don't support atomic moves; fall back to a normal move.
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException | RuntimeException ex) {
            return false; // the UI will warn the player that scores weren't saved
        }
    }

    /**
     * Sorts highest score first.
     * List.sort is a STABLE sort, so when two scores tie, whoever got the score
     * first stays above the later one - a fair tie-break.
     */
    private static void sort(List<ScoreEntry> table) {
        table.sort(Comparator.comparingDouble(ScoreEntry::getScore).reversed());
    }

    /**
     * Cleans a name before storing it.
     * Commas are replaced because they would break our "name,score" file format;
     * control characters (like newlines) are removed so one entry can't
     * split into two lines. Blank names become "Unknown"; long names are cut to 20.
     */
    static String sanitise(String name) {
        String n = name == null ? "" : name.replaceAll("[,\\p{Cntrl}]", " ").trim();
        if (n.isEmpty()) {
            n = "Unknown";
        }
        return n.length() > MAX_NAME ? n.substring(0, MAX_NAME) : n;
    }

    /** Only tables 2, 3 and 4 exist - anything else is a programming error. */
    private static void checkMatches(int matches) {
        if (matches < TurnSetup.MIN_MATCHES || matches > TurnSetup.MAX_MATCHES) {
            throw new IllegalArgumentException("matches must be 2-4");
        }
    }
}
