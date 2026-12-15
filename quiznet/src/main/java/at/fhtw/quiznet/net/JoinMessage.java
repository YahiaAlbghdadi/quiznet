package at.fhtw.quiznet.net;

/** Client -> server: player wants to join with a name. */
public class JoinMessage extends Message {
    private final String playerName;

    public JoinMessage(String playerName) {
        super(Protocol.JOIN);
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
