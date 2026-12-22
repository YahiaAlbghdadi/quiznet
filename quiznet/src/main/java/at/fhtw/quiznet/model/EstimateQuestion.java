package at.fhtw.quiznet.model;

/** Question where players guess a whole number. The closest guess wins. */
public class EstimateQuestion extends Question {

    private final int correctValue;

    public EstimateQuestion(String text, int correctValue) {
        this(text, correctValue, DEFAULT_POINTS);
    }

    public EstimateQuestion(String text, int correctValue, int points) {
        super(text, points);
        this.correctValue = correctValue;
    }

    /** How far the guess is away from the correct value. */
    public long getDistance(int guess) {
        long difference = (long) guess - correctValue;
        return Math.abs(difference);
    }

    @Override
    public boolean checkAnswer(String answer) {
        try {
            return Integer.parseInt(answer.trim()) == correctValue;
        } catch (NumberFormatException | NullPointerException e) {
            return false;
        }
    }

    @Override
    public String getCorrectAnswer() {
        return String.valueOf(correctValue);
    }

    @Override
    public String getType() {
        return "EST";
    }
}
