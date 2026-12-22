package at.fhtw.quiznet.net;

import java.util.List;

/** Server -> client: next question with its answer options. */
public class QuestionMessage extends Message {
    private final int questionNr;
    private final String text;
    private final List<String> options;

    public QuestionMessage(int questionNr, String text, List<String> options) {
        super(Protocol.QUESTION);
        this.questionNr = questionNr;
        this.text = text;
        this.options = options;
    }

    public int getQuestionNr() {
        return questionNr;
    }

    public String getText() {
        return text;
    }

    public List<String> getOptions() {
        return options;
    }

    @Override
    public String encode() {
        return getType() + Protocol.SEPARATOR + questionNr + Protocol.SEPARATOR + text
                + Protocol.SEPARATOR + String.join(Protocol.SEPARATOR, options);
    }
}
