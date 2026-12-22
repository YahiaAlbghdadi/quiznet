package at.fhtw.quiznet.model;

/** Thrown when a line in the question CSV file is invalid. */
public class QuestionFormatException extends Exception {

    private final int lineNumber;

    public QuestionFormatException(String message, int lineNumber) {
        super("Zeile " + lineNumber + ": " + message);
        this.lineNumber = lineNumber;
    }

    public QuestionFormatException(String message, int lineNumber, Throwable cause) {
        super("Zeile " + lineNumber + ": " + message, cause);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
