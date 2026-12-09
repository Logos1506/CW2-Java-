package rankmatch.util;

/** Thrown when standard input ends while the program still needs input. */
public class InputClosedException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public InputClosedException() {
        super("Input stream closed");
    }
}
