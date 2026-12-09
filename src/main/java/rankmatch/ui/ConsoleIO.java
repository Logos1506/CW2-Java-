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
 * Validated console input/output. Every read method re-prompts until the input is valid.
 *
 * <p>WALKTHROUGH: This is the ONLY class that touches the Scanner. All reading
 * follows the same pattern:
 * <pre>
 *   loop forever:
 *       read a line
 *       ask InputValidator if it's valid
 *       if valid   -> return it
 *       otherwise  -> print a helpful message and loop again
 * </pre>
 * So the program can never crash on bad input - the user just gets asked again.
 *
 * <p>The input and output streams are passed in rather than hard-coded to
 * System.in / System.out. That lets the tests feed in scripted keystrokes and
 * capture everything that gets printed.
 */
public class ConsoleIO {
    private final Scanner in;
    private final PrintStream out;

    public ConsoleIO(InputStream input, PrintStream output) {
        this.in = new Scanner(input, StandardCharsets.UTF_8.name());
        this.out = output;
    }

    // --- Output helpers --------------------------------------------------

    public void println(String text) {
        out.println(text);
    }

    public void println() {
        out.println();
    }

    /** Prints without a newline, used for prompts so the user types on the same line. */
    public void print(String text) {
        out.print(text);
        out.flush(); // make sure the prompt appears before we wait for input
    }

    // --- Input helpers ---------------------------------------------------

    /**
     * Reads one raw line. We always read whole lines (never nextInt()), which
     * avoids the classic Scanner bug where a leftover newline gets read later.
     *
     * @throws InputClosedException on end of input
     */
    public String readLine(String prompt) {
        print(prompt);
        if (!in.hasNextLine()) {
            throw new InputClosedException(); // input has ended - exit cleanly (see Main)
        }
        return in.nextLine();
    }

    /** Reads an integer in [min, max], re-prompting on any invalid entry (text, blanks, out of range). */
    public int readInt(String prompt, int min, int max) {
        while (true) {
            OptionalInt v = InputValidator.parseIntInRange(readLine(prompt), min, max);
            if (v.isPresent()) {
                return v.getAsInt();
            }
            println("  Invalid input. Please enter a whole number from " + min + " to " + max + ".");
        }
    }

    /** Reads a valid player name, re-prompting when blank, too long or containing commas. */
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

    /** Reads a card rank (A, 2-10, J, Q, K) using Rank.fromSymbol for the parsing. */
    public Rank readRank(String prompt) {
        while (true) {
            Optional<Rank> r = Rank.fromSymbol(readLine(prompt));
            if (r.isPresent()) {
                return r.get();
            }
            println("  Invalid rank. Enter one of: A 2 3 4 5 6 7 8 9 10 J Q K.");
        }
    }

    /** Reads a yes/no answer (y, yes, n, no - any case). */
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
