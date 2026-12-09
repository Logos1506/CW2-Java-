package rankmatch.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rankmatch.persistence.HighScoreManager;
import rankmatch.util.InputClosedException;

/**
 * End-to-end tests driving the console with scripted input.
 *
 * WALKTHROUGH: Instead of a real keyboard, we feed the app a String where each
 * "\n" is the user pressing Enter. Everything it prints is captured in a
 * ByteArrayOutputStream so we can check the text. This tests the whole program
 * together, including deliberately bad input.
 */
class ConsoleAppTest {

    @TempDir
    Path dir;

    private String run(String script) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        ConsoleIO io = new ConsoleIO(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)), out);
        ConsoleApp app = new ConsoleApp(io, new HighScoreManager(dir), new Random(1));
        try {
            app.run();
        } catch (InputClosedException ignored) {
            // script ended early; fine for these tests
        }
        return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
    }

    @Test
    void garbageInputNeverCrashesAndReprompts() {
        String out = run("abc\n\n99\n-1\n5\n");
        assertTrue(out.contains("Invalid input"));
        assertTrue(out.contains("Goodbye"));
    }

    @Test
    void computerOnlyGameRunsWithoutFurtherInput() {
        // Play, 2 players: Computer, computer; then no high scores view, no replay; exit.
        String out = run("1\n2\nComputer\nCOMPUTER\nn\nn\n5\n");
        assertTrue(out.contains("Computer player detected"));
        assertTrue(out.contains("ROUND SUMMARY"));
        assertTrue(out.contains("Goodbye"));
    }

    @Test
    void humanTurnWithBadEntriesThenReplay() {
        StringBuilder in = new StringBuilder();
        in.append("1\n");                // play
        in.append("0\nx\n1\n");          // players: invalid, invalid, 1
        in.append("\n,\nAnn\n");         // names: blank, comma, valid
        in.append("Z\n1\nK\n");          // rank: invalid, invalid, K
        in.append("9\n1\n2\n");          // matches: invalid, invalid, 2
        in.append("1\n53\nfoo\n20\n");   // guess: below min, above max, text, valid
        in.append("y\n");                // view high scores
        in.append("maybe\ny\n");         // replay: invalid then yes
        for (int i = 0; i < 60; i++) {
            in.append("\n");             // step through replay
        }
        in.append("5\n");
        String out = run(in.toString());
        assertTrue(out.contains("Invalid name"));
        assertTrue(out.contains("Invalid rank"));
        assertTrue(out.contains("HIGH SCORES"));
        assertTrue(out.contains("GAME REPLAY"));
        assertTrue(out.contains("End of replay"));
        assertTrue(out.contains("Analysis:"));
    }

    @Test
    void emptyInputStreamEndsGracefully() {
        assertDoesNotThrow(() -> run(""));
    }

    @Test
    void replayBeforeAnyGameIsHandled() {
        String out = run("3\n4\n2\n5\n");
        assertTrue(out.contains("No game has been played"));
        assertTrue(out.contains("expected 21.2 cards"));
    }
}
