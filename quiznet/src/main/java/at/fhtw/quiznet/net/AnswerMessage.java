package at.fhtw.quiznet.net;

/** Client -> server: the index of the option the player picked for a question. */
public class AnswerMessage extends Message {
    private final int questionNr;
    private final int answerIndex;

    public AnswerMessage(int questionNr, int answerIndex) {
        super(Protocol.ANSWER);
        this.questionNr = questionNr;
        this.answerIndex = answerIndex;
    }

    public int getQuestionNr() {
        return questionNr;
    }

    public int getAnswerIndex() {
        return answerIndex;
    }

    @Override
    public String encode() {
        return getType() + Protocol.SEPARATOR + questionNr + Protocol.SEPARATOR + answerIndex;
    }
}
