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
 * Persistent high-score tables for 2, 3 and 4 matches, stored as
 * {@code name,score} lines in {@code highscores_N.txt}.
 * Missing or corrupt files never throw; problems are reported via
 * {@link #getWarnings()}.
 */
public final class HighScoreManager {
    public static final int TOP_N = 5;
    static final int MAX_STORED = 100;
    static final int MAX_NAME = 20;

    private final Path directory;
    private final Map<Integer, List<ScoreEntry>> tables = new HashMap<>();
    private final List<String> warnings = new ArrayList<>();

    public HighScoreManager(Path directory) {
        this.directory = directory;
        for (int m = TurnSetup.MIN_MATCHES; m <= TurnSetup.MAX_MATCHES; m++) {
            tables.put(m, load(m));
        }
    }

    public Path fileFor(int matches) {
        checkMatches(matches);
        return directory.resolve("highscores_" + matches + ".txt");
    }

    /**
     * Adds a score and saves the table.
     *
     * @return false if the file could not be written (the score is still kept in
     *         memory)
     */
    public synchronized boolean addScore(int matches, String name, double score) {
        checkMatches(matches);
        if (Double.isNaN(score) || Double.isInfinite(score) || score < 0) {
            throw new IllegalArgumentException("Invalid score: " + score);
        }
        List<ScoreEntry> table = tables.get(matches);
        table.add(new ScoreEntry(sanitise(name), score));
        sort(table);
        while (table.size() > MAX_STORED) {
            table.remove(table.size() - 1);
        }
        return save(matches, table);
    }

    /** @return up to {@link #TOP_N} entries, highest score first */
    public synchronized List<ScoreEntry> getTop(int matches) {
        checkMatches(matches);
        List<ScoreEntry> table = tables.get(matches);
        return Collections.unmodifiableList(
                new ArrayList<>(table.subList(0, Math.min(TOP_N, table.size()))));
    }

    public synchronized List<ScoreEntry> getAll(int matches) {
        checkMatches(matches);
        return Collections.unmodifiableList(new ArrayList<>(tables.get(matches)));
    }

    public List<String> getWarnings() {
        return Collections.unmodifiableList(warnings);
    }

    private List<ScoreEntry> load(int matches) {
        List<ScoreEntry> table = new ArrayList<>();
        Path file = fileFor(matches);
        if (!Files.exists(file)) {
            return table;
        }
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            int skipped = 0;
            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                ScoreEntry e = parseLine(line);
                if (e == null) {
                    skipped++;
                } else {
                    table.add(e);
                }
            }
            if (skipped > 0) {
                warnings.add(file.getFileName() + ": skipped " + skipped + " corrupted line(s).");
            }
        } catch (IOException | RuntimeException ex) {
            // Includes MalformedInputException for files that are not valid UTF-8.
            warnings.add(file.getFileName() + ": could not be read (" + ex.getClass().getSimpleName()
                    + "); starting with an empty table.");
            table.clear();
        }
        sort(table);
        while (table.size() > MAX_STORED) {
            table.remove(table.size() - 1);
        }
        return table;
    }

    /** @return the parsed entry, or null if the line is corrupt */
    static ScoreEntry parseLine(String line) {
        int idx = line.lastIndexOf(',');
        if (idx <= 0 || idx == line.length() - 1) {
            return null;
        }
        String name = line.substring(0, idx).trim();
        if (name.isEmpty()) {
            return null;
        }
        try {
            double score = Double.parseDouble(line.substring(idx + 1).trim());
            if (Double.isNaN(score) || Double.isInfinite(score) || score < 0) {
                return null;
            }
            return new ScoreEntry(sanitise(name), score);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private boolean save(int matches, List<ScoreEntry> table) {
        Path file = fileFor(matches);
        try {
            if (directory != null && !Files.exists(directory)) {
                Files.createDirectories(directory);
            }
            List<String> lines = new ArrayList<>();
            for (ScoreEntry e : table) {
                lines.add(e.getName() + "," + String.format(Locale.ROOT, "%.1f", e.getScore()));
            }
            // Write to a temp file then move it into place, so a failed write
            // never leaves a half-written score file.
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.write(tmp, lines, StandardCharsets.UTF_8);
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicFailed) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException | RuntimeException ex) {
            return false;
        }
    }

    /** Stable sort, highest first, so earlier entries stay ahead on ties. */
    private static void sort(List<ScoreEntry> table) {
        table.sort(Comparator.comparingDouble(ScoreEntry::getScore).reversed());
    }

    /** Removes commas and control characters, which would break the file format. */
    static String sanitise(String name) {
        String n = name == null ? "" : name.replaceAll("[,\\p{Cntrl}]", " ").trim();
        if (n.isEmpty()) {
            n = "Unknown";
        }
        return n.length() > MAX_NAME ? n.substring(0, MAX_NAME) : n;
    }

    private static void checkMatches(int matches) {
        if (matches < TurnSetup.MIN_MATCHES || matches > TurnSetup.MAX_MATCHES) {
            throw new IllegalArgumentException("matches must be 2-4");
        }
    }
}
