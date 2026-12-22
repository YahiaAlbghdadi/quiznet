package at.fhtw.quiznet.model;

/** Base class of the question hierarchy (MultipleChoiceQuestion, TrueFalseQuestion, ...). */
public abstract class Question {

    public static final int DEFAULT_POINTS = 100;

    private final String text;
    private final int points;

    protected Question(String text) {
        this(text, DEFAULT_POINTS);
    }

    protected Question(String text, int points) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Fragetext darf nicht leer sein");
        }
        if (points <= 0) {
            throw new IllegalArgumentException("Punkte müssen positiv sein");
        }
        this.text = text.trim();
        this.points = points;
    }

    public String getText() {
        return text;
    }

    public int getPoints() {
        return points;
    }

    /** Checks the answer a player sent (as received over the network). */
    public abstract boolean checkAnswer(String answer);

    /** Short type code, same as in the CSV file (e.g. "MC", "TF"). */
    public abstract String getType();

    @Override
    public String toString() {
        return "[" + getType() + "] " + text;
    }
}
