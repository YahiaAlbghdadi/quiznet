package at.fhtw.quiznet.net;

public class QuestionMessage extends Message {
    private final String payload;

    public QuestionMessage(String payload) {
        super("QUESTION");
        this.payload = payload;
    }

    public String getPayload() {
        return payload;
    }

    @Override
    public String encode() {
        return getType() + "|" + payload;
    }
}
