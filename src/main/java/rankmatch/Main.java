package rankmatch;

import java.nio.file.Paths;
import java.util.Random;
import rankmatch.persistence.HighScoreManager;
import rankmatch.ui.ConsoleApp;
import rankmatch.ui.ConsoleIO;
import rankmatch.util.InputClosedException;

/** Entry point for the RankMatch console game. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        ConsoleIO io = new ConsoleIO(System.in, System.out);
        ConsoleApp app = new ConsoleApp(io, new HighScoreManager(Paths.get(".")), new Random());
        try {
            app.run();
        } catch (InputClosedException e) {
            io.println();
            io.println("Input closed. Goodbye!");
        }
    }
}
