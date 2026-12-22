package at.fhtw.quiznet.net;

import java.util.List;

/** Server -> client: final ranking, e.g. ["Anna: 200", "Ben: 100"], best first. */
public class ResultMessage extends Message {
    private final List<String> rankings;

    public ResultMessage(List<String> rankings) {
        super(Protocol.RESULT);
        this.rankings = rankings;
    }

    public List<String> getRankings() {
        return rankings;
    }

    @Override
    public String encode() {
        return getType() + Protocol.SEPARATOR + String.join(Protocol.SEPARATOR, rankings);
    }
}
