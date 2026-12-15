package at.fhtw.quiznet.net;

public class AnswerMessage extends Message {
    private final String answer;

    public AnswerMessage(String answer) {
        super("ANSWER");
        this.answer = answer;
    }

    public String getAnswer() {
        return answer;
    }

    @Override
    public String encode() {
        return getType() + "|" + answer;
    }
}
