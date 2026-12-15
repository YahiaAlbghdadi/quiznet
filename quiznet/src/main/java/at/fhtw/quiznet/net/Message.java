package at.fhtw.quiznet.net;

public abstract class Message {
    private final String type;

    protected Message(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public abstract String encode();
}
