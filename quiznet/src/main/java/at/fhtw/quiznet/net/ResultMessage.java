package at.fhtw.quiznet.net;

public class ResultMessage extends Message {
    private final String summary;

    public ResultMessage(String summary) {
        super("RESULT");
        this.summary = summary;
    }

    public String getSummary() {
        return summary;
    }

    @Override
    public String encode() {
        return getType() + "|" + summary;
    }
}
