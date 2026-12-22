package at.fhtw.quiznet.net;

import java.util.List;

/** Server -> client: next question with its time limit and answer options. */
public class QuestionMessage extends Message {
    private final int questionNr;
    private final String questionType;
    private final int seconds;
    private final String text;
    private final List<String> options;

    public QuestionMessage(int questionNr, String questionType, int seconds, String text, List<String> options) {
        super(Protocol.QUESTION);
        this.questionNr = questionNr;
        this.questionType = questionType;
        this.seconds = seconds;
        this.text = text;
        this.options = options;
    }

    public int getQuestionNr() {
        return questionNr;
    }

    public String getQuestionType() {
        return questionType;
    }

    public int getSeconds() {
        return seconds;
    }

    public String getText() {
        return text;
    }

    /** Empty for estimate questions. */
    public List<String> getOptions() {
        return options;
    }

    @Override
    public String encode() {
        String line = getType() + Protocol.SEPARATOR + questionNr + Protocol.SEPARATOR + questionType
                + Protocol.SEPARATOR + seconds + Protocol.SEPARATOR + text;
        for (String option : options) {
            line = line + Protocol.SEPARATOR + option;
        }
        return line;
    }
}
