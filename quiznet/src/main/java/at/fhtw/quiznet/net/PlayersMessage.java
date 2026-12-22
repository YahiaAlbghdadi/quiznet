package at.fhtw.quiznet.net;

import java.util.List;

/** Server -> client: names of all players currently in the lobby. */
public class PlayersMessage extends Message {
    private final List<String> playerNames;

    public PlayersMessage(List<String> playerNames) {
        super(Protocol.PLAYERS);
        this.playerNames = playerNames;
    }

    public List<String> getPlayerNames() {
        return playerNames;
    }

    @Override
    public String encode() {
        return getType() + Protocol.SEPARATOR + String.join(Protocol.SEPARATOR, playerNames);
    }
}
