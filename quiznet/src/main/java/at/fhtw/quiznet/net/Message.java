package at.fhtw.quiznet.net;

public abstract class Message {
    private final String type;

    protected Message(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    // Serializes the message into a wire-safe string representation.
    public abstract String encode();
}
