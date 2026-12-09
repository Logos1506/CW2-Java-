package rankmatch.ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Scanner;
import rankmatch.model.Rank;
import rankmatch.util.InputClosedException;
import rankmatch.util.InputValidator;

/**
 * Console input/output. Each read method re-prompts until the input is valid.
 */
public class ConsoleIO {
    private final Scanner in;
    private final PrintStream out;

    public ConsoleIO(InputStream input, PrintStream output) {
        this.in = new Scanner(input, StandardCharsets.UTF_8.name());
        this.out = output;
    }

    public void println(String text) {
        out.println(text);
    }

    public void println() {
        out.println();
    }

    public void print(String text) {
        out.print(text);
        out.flush();
    }

    /** @throws InputClosedException on end of input */
    public String readLine(String prompt) {
        print(prompt);
        if (!in.hasNextLine()) {
            throw new InputClosedException();
        }
        return in.nextLine();
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            OptionalInt v = InputValidator.parseIntInRange(readLine(prompt), min, max);
            if (v.isPresent()) {
                return v.getAsInt();
            }
            println("  Invalid input. Please enter a whole number from " + min + " to " + max + ".");
        }
    }

    public String readName(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (InputValidator.isValidName(line)) {
                return line.trim();
            }
            println("  Invalid name. Use 1-" + InputValidator.MAX_NAME_LENGTH
                    + " characters, no commas.");
        }
    }

    public Rank readRank(String prompt) {
        while (true) {
            Optional<Rank> r = Rank.fromSymbol(readLine(prompt));
            if (r.isPresent()) {
                return r.get();
            }
            println("  Invalid rank. Enter one of: A 2 3 4 5 6 7 8 9 10 J Q K.");
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            Optional<Boolean> b = InputValidator.parseYesNo(readLine(prompt));
            if (b.isPresent()) {
                return b.get();
            }
            println("  Please answer y or n.");
        }
    }
}
