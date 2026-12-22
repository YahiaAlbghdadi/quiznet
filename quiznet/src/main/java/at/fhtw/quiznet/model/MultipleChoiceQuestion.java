package at.fhtw.quiznet.model;

import java.util.List;

/** Question with several answer options, exactly one is correct. The answer is the option index. */
public class MultipleChoiceQuestion extends Question {

    private final List<String> options;
    private final int correctIndex;

    public MultipleChoiceQuestion(String text, List<String> options, int correctIndex) {
        this(text, options, correctIndex, DEFAULT_POINTS);
    }

    public MultipleChoiceQuestion(String text, List<String> options, int correctIndex, int points) {
        super(text, points);
        if (options == null || options.size() < 2) {
            throw new IllegalArgumentException("Mindestens zwei Antwortmöglichkeiten nötig");
        }
        for (String option : options) {
            if (option == null || option.isBlank()) {
                throw new IllegalArgumentException("Antwortmöglichkeiten dürfen nicht leer sein");
            }
        }
        if (correctIndex < 0 || correctIndex >= options.size()) {
            throw new IllegalArgumentException("Richtige Antwort " + correctIndex + " existiert nicht");
        }
        this.options = List.copyOf(options);
        this.correctIndex = correctIndex;
    }

    public List<String> getOptions() {
        return options;
    }

    public int getCorrectIndex() {
        return correctIndex;
    }

    public String getCorrectAnswer() {
        return options.get(correctIndex);
    }

    @Override
    public boolean checkAnswer(String answer) {
        try {
            return Integer.parseInt(answer.trim()) == correctIndex;
        } catch (NumberFormatException | NullPointerException e) {
            return false;
        }
    }

    @Override
    public String getType() {
        return "MC";
    }
}
