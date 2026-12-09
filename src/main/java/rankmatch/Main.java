package rankmatch;

import java.nio.file.Paths;
import java.util.Random;
import rankmatch.persistence.HighScoreManager;
import rankmatch.ui.ConsoleApp;
import rankmatch.ui.ConsoleIO;
import rankmatch.util.InputClosedException;

/**
 * Entry point for the RankMatch console game.
 *
 * <p>WALKTHROUGH - a good place to START the video. The program is split into
 * five packages, each with one job (separation of concerns):
 * <ul>
 *   <li><b>model</b> - the data: Card, Rank, Suit, Deck, TurnSetup, TurnResult, GameReplay</li>
 *   <li><b>service</b> - the game rules and maths: TurnEngine, ScoreCalculator,
 *       ComputerPlayer, ProbabilityService</li>
 *   <li><b>persistence</b> - saving/loading: HighScoreManager, ScoreEntry</li>
 *   <li><b>ui</b> - the console screens: ConsoleApp, ConsoleIO</li>
 *   <li><b>util</b> - input validation helpers: InputValidator, InputClosedException</li>
 * </ul>
 *
 * <p>Main's only job is to create the objects and connect them together
 * ("wiring"). Each class receives what it needs through its constructor
 * (dependency injection) instead of creating it itself. This is the
 * Dependency Inversion idea from SOLID, and it's why the tests can swap in
 * fake input, a temporary folder and a seeded Random.
 */
public final class Main {
    // Nobody should create a Main object - it only has the static main method.
    private Main() {
    }

    public static void main(String[] args) {
        // Real keyboard and screen.
        ConsoleIO io = new ConsoleIO(System.in, System.out);
        // High-score files live in the folder the game is run from ("." = current folder).
        // A normal (unseeded) Random gives a different shuffle every game.
        ConsoleApp app = new ConsoleApp(io, new HighScoreManager(Paths.get(".")), new Random());
        try {
            app.run();
        } catch (InputClosedException e) {
            // The input stream ended (e.g. Ctrl+Z / Ctrl+D). Exit politely instead of
            // printing a stack trace.
            io.println();
            io.println("Input closed. Goodbye!");
        }
    }
}
