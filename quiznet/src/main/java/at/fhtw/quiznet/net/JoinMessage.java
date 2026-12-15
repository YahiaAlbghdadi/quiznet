package at.fhtw.quiznet.net;

public class JoinMessage extends Message {
    private final String playerName;

    public JoinMessage(String playerName) {
        super("JOIN");
        this.playerName = playerName;
    }

    public String getPlayerName() {
        return playerName;
    }

    @Override
    public String encode() {
        return getType() + "|" + playerName;
    }
}
