package rankmatch.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * WALKTHROUGH: Tests sorting, top-5 truncation, saving/reloading, and robustness
 * against missing, corrupt or unwritable files.
 */
class HighScoreManagerTest {

    // @TempDir: JUnit creates a fresh empty folder for each test and deletes it
    // afterwards, so these tests never touch the real high-score files.
    @TempDir
    Path dir;

    @Test
    void emptyWhenNoFiles() {
        HighScoreManager m = new HighScoreManager(dir);
        assertTrue(m.getTop(2).isEmpty());
        assertTrue(m.getWarnings().isEmpty());
    }

    @Test
    void sortsDescendingAndKeepsTopFive() {
        HighScoreManager m = new HighScoreManager(dir);
        double[] scores = {1.0, 9.5, 3.0, 7.0, 2.0, 8.0, 4.0};
        for (int i = 0; i < scores.length; i++) {
            assertTrue(m.addScore(3, "P" + i, scores[i]));
        }
        List<ScoreEntry> top = m.getTop(3);
        assertEquals(5, top.size());
        assertEquals(9.5, top.get(0).getScore());
        assertEquals(8.0, top.get(1).getScore());
        assertEquals(7.0, top.get(2).getScore());
        assertEquals(4.0, top.get(3).getScore());
        assertEquals(3.0, top.get(4).getScore());
        assertEquals(7, m.getAll(3).size());
    }

    @Test
    void tablesAreIndependent() {
        HighScoreManager m = new HighScoreManager(dir);
        m.addScore(2, "A", 1.0);
        m.addScore(4, "B", 2.0);
        assertEquals(1, m.getTop(2).size());
        assertEquals(0, m.getTop(3).size());
        assertEquals("B", m.getTop(4).get(0).getName());
    }

    @Test
    void tiesKeepEarlierEntryFirst() {
        HighScoreManager m = new HighScoreManager(dir);
        m.addScore(2, "First", 5.0);
        m.addScore(2, "Second", 5.0);
        assertEquals("First", m.getTop(2).get(0).getName());
    }

    // Simulates restarting the program: save with one manager, then create a
    // NEW manager on the same folder and check it loads the same scores.
    @Test
    void persistsAcrossRestart() {
        HighScoreManager m = new HighScoreManager(dir);
        m.addScore(2, "Alice", 4.5);
        m.addScore(2, "Bob", 6.0);
        assertTrue(Files.exists(dir.resolve("highscores_2.txt")));

        HighScoreManager reloaded = new HighScoreManager(dir);
        List<ScoreEntry> top = reloaded.getTop(2);
        assertEquals(2, top.size());
        assertEquals("Bob", top.get(0).getName());
        assertEquals(6.0, top.get(0).getScore());
        assertEquals("Alice", top.get(1).getName());
    }

    // Writes a file full of bad lines on purpose; only the 2 good lines should load.
    @Test
    void corruptLinesAreSkippedWithoutCrashing() throws IOException {
        Files.write(dir.resolve("highscores_3.txt"),
                List.of("Good,5.0", "garbage", ",3.0", "NoScore,", "Bad,abc", "Neg,-4", "NaN,NaN", "",
                        "Also Good,2.5"),
                StandardCharsets.UTF_8);
        HighScoreManager m = new HighScoreManager(dir);
        assertEquals(2, m.getAll(3).size());
        assertEquals("Good", m.getTop(3).get(0).getName());
        assertFalse(m.getWarnings().isEmpty());
    }

    @Test
    void binaryGarbageFileDoesNotCrash() throws IOException {
        Files.write(dir.resolve("highscores_4.txt"), new byte[] {(byte) 0xff, (byte) 0xfe, 0x00, (byte) 0xc3, 0x28});
        HighScoreManager m = assertDoesNotThrow(() -> new HighScoreManager(dir));
        assertTrue(m.getTop(4).isEmpty());
    }

    @Test
    void directoryInPlaceOfFileDoesNotCrash() throws IOException {
        Files.createDirectory(dir.resolve("highscores_2.txt"));
        HighScoreManager m = assertDoesNotThrow(() -> new HighScoreManager(dir));
        assertTrue(m.getTop(2).isEmpty());
    }

    @Test
    void saveFailureReturnsFalseAndKeepsInMemory() throws IOException {
        Path blocker = dir.resolve("notADir");
        Files.write(blocker, new byte[] {1});
        HighScoreManager m = new HighScoreManager(blocker); // "directory" is actually a file
        assertFalse(m.addScore(2, "X", 1.0));
        assertEquals(1, m.getTop(2).size());
    }

    @Test
    void missingDirectoryIsCreatedOnSave() {
        Path sub = dir.resolve("a").resolve("b");
        HighScoreManager m = new HighScoreManager(sub);
        assertTrue(m.addScore(2, "X", 1.0));
        assertTrue(Files.exists(sub.resolve("highscores_2.txt")));
    }

    @Test
    void namesWithCommasAndBlanksAreSanitised() {
        HighScoreManager m = new HighScoreManager(dir);
        m.addScore(2, "Smith, John", 2.0);
        m.addScore(2, "   ", 1.0);
        m.addScore(2, null, 0.5);
        HighScoreManager reloaded = new HighScoreManager(dir);
        assertEquals(3, reloaded.getAll(2).size());
        assertEquals("Smith  John", reloaded.getTop(2).get(0).getName());
        assertEquals("Unknown", reloaded.getTop(2).get(1).getName());
    }

    @Test
    void invalidArgumentsRejected() {
        HighScoreManager m = new HighScoreManager(dir);
        assertThrows(IllegalArgumentException.class, () -> m.addScore(1, "A", 1.0));
        assertThrows(IllegalArgumentException.class, () -> m.addScore(5, "A", 1.0));
        assertThrows(IllegalArgumentException.class, () -> m.addScore(2, "A", -1.0));
        assertThrows(IllegalArgumentException.class, () -> m.addScore(2, "A", Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> m.getTop(7));
    }

    @Test
    void storedEntriesAreCapped() {
        HighScoreManager m = new HighScoreManager(dir);
        for (int i = 0; i < HighScoreManager.MAX_STORED + 20; i++) {
            m.addScore(2, "P", i);
        }
        assertEquals(HighScoreManager.MAX_STORED, m.getAll(2).size());
    }
}
