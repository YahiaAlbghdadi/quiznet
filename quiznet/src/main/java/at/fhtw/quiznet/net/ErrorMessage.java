package at.fhtw.quiznet.net;

/** Server -> client: something went wrong, e.g. the name is already taken. */
public class ErrorMessage extends Message {
    private final String text;

    public ErrorMessage(String text) {
        super(Protocol.ERROR);
        this.text = text;
    }

    public String getText() {
        return text;
    }

    @Override
    public String encode() {
        return getType() + Protocol.SEPARATOR + text;
    }
}
