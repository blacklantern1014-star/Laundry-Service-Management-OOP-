package exception;

// Our own exception. We throw it when the user enters something wrong.
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}

