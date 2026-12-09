package rankmatch.util;

/**
 * Thrown when standard input ends (EOF) while the program still needs input.
 *
 * <p>WALKTHROUGH: This happens if the user presses Ctrl+Z (Windows) / Ctrl+D (Mac/Linux),
 * or when input is piped in from a file that runs out. Instead of crashing with a
 * NoSuchElementException from Scanner, we throw this custom exception, and
 * {@code Main} catches it to say a polite "Goodbye" and exit cleanly.
 *
 * <p>It extends RuntimeException (an "unchecked" exception) so we don't have to add
 * "throws" to every single input method.
 */
public class InputClosedException extends RuntimeException {
    // Exceptions are Serializable; declaring this ID avoids a compiler warning.
    private static final long serialVersionUID = 1L;

    public InputClosedException() {
        super("Input stream closed");
    }
}
