package at.fhtw.quiznet.net;

/** Server -> client: the join was accepted. */
public class WelcomeMessage extends Message {
    private final String playerName;

    public WelcomeMessage(String playerName) {
        super(Protocol.WELCOME);
        this.playerName = playerName;
    }

    public String getPlayerName() {
        return playerName;
    }

    @Override
    public String encode() {
        return getType() + Protocol.SEPARATOR + playerName;
    }
}
