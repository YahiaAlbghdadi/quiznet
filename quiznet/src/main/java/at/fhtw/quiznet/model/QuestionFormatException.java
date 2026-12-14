package at.fhtw.quiznet.model;

/** Thrown when a line in the question CSV file is invalid. */
public class QuestionFormatException extends Exception {
    // TODO: (Yahia) store line number, constructors (message + line, message + line + cause)

    public QuestionFormatException(String message) {
        super(message);
    }
}
