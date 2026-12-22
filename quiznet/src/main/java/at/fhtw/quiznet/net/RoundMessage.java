package at.fhtw.quiznet.net;

import java.util.List;

/** Server -> client: result of one question for one player, with the current ranking. */
public class RoundMessage extends Message {
    private final int questionNr;
    private final int points;
    private final String correctAnswer;
    private final List<String> rankings;

    public RoundMessage(int questionNr, int points, String correctAnswer, List<String> rankings) {
        super(Protocol.ROUND);
        this.questionNr = questionNr;
        this.points = points;
        this.correctAnswer = correctAnswer;
        this.rankings = rankings;
    }

    public int getQuestionNr() {
        return questionNr;
    }

    /** Points this player got for the question, 0 = wrong or no answer. */
    public int getPoints() {
        return points;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public List<String> getRankings() {
        return rankings;
    }

    @Override
    public String encode() {
        return getType() + Protocol.SEPARATOR + questionNr + Protocol.SEPARATOR + points
                + Protocol.SEPARATOR + correctAnswer
                + Protocol.SEPARATOR + String.join(Protocol.SEPARATOR, rankings);
    }
}
