package exception;

// Thrown when the current meter reading is less than the previous reading
public class InvalidReadingException extends Exception {

    public InvalidReadingException(String message) {
        super(message);
    }
}
