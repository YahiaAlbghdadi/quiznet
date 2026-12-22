package at.fhtw.quiznet.net;

/** Client -> server: the option index or the guessed number of the player. */
public class AnswerMessage extends Message {
    private final int questionNr;
    private final int answer;

    public AnswerMessage(int questionNr, int answer) {
        super(Protocol.ANSWER);
        this.questionNr = questionNr;
        this.answer = answer;
    }

    public int getQuestionNr() {
        return questionNr;
    }

    public int getAnswer() {
        return answer;
    }

    @Override
    public String encode() {
        return getType() + Protocol.SEPARATOR + questionNr + Protocol.SEPARATOR + answer;
    }
}
