package at.fhtw.quiznet.model;

import java.util.List;

/** Multiple choice question with only the options Wahr (index 0) / Falsch (index 1). */
public class TrueFalseQuestion extends MultipleChoiceQuestion {

    public TrueFalseQuestion(String text, boolean correct) {
        this(text, correct, DEFAULT_POINTS);
    }

    public TrueFalseQuestion(String text, boolean correct, int points) {
        super(text, List.of("Wahr", "Falsch"), correct ? 0 : 1, points);
    }

    /** Accepts the option index like a MC question, but also the words "wahr" / "falsch". */
    @Override
    public boolean checkAnswer(String answer) {
        if (answer == null) {
            return false;
        }
        if (answer.trim().equalsIgnoreCase("wahr")) {
            return getCorrectIndex() == 0;
        }
        if (answer.trim().equalsIgnoreCase("falsch")) {
            return getCorrectIndex() == 1;
        }
        return super.checkAnswer(answer);
    }

    @Override
    public String getType() {
        return "TF";
    }
}
