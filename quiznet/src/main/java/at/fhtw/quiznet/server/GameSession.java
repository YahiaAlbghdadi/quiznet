package at.fhtw.quiznet.server;

import at.fhtw.quiznet.model.MultipleChoiceQuestion;
import at.fhtw.quiznet.model.Player;
import at.fhtw.quiznet.model.Question;
import at.fhtw.quiznet.net.Protocol;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Runs one game on its own thread: sends questions, collects answers, calculates scores. */
class GameSession implements Runnable {

    private final QuizServer server;
    private final List<Question> questions;
    private final List<Player> players;
    private final int secondsPerQuestion;
    private final int pauseMillis;

    private final Map<Player, String> answers = new HashMap<>(); // answers to the current question
    private int currentNr = 0;                                    // 0 = no question open
    private volatile boolean running = true;

    GameSession(QuizServer server, List<Question> questions, List<Player> players,
                int secondsPerQuestion, int pauseMillis) {
        this.server = server;
        this.questions = new ArrayList<>(questions);
        this.players = new ArrayList<>(players);
        this.secondsPerQuestion = secondsPerQuestion;
        this.pauseMillis = pauseMillis;
    }

    @Override
    public void run() {
        for (Player player : players) {
            player.resetScore();
        }
        server.log("Spiel gestartet mit " + players.size() + " Spielern");
        try {
            for (int i = 0; i < questions.size() && running; i++) {
                playQuestion(i + 1, questions.get(i));
                Thread.sleep(pauseMillis);
            }
        } catch (InterruptedException e) {
            server.log("Spiel abgebrochen");
        }
        server.broadcast(Protocol.END + ";" + ranking());
        server.log("Spiel beendet: " + ranking());
        server.gameFinished();
    }

    private void playQuestion(int nr, Question question) throws InterruptedException {
        startQuestion(nr);
        server.log("Frage " + nr + ": " + question.getText());
        server.broadcast(questionMessage(nr, question));

        // wait until everyone answered or the time is up
        long end = System.currentTimeMillis() + secondsPerQuestion * 1000L;
        while (running && System.currentTimeMillis() < end && !allAnswered()) {
            Thread.sleep(100);
        }

        Map<Player, String> given = closeQuestion();
        for (Player player : given.keySet()) {
            if (question.checkAnswer(given.get(player))) {
                player.addPoints(question.getPoints());
            }
        }
        int correctIndex = -1;
        if (question instanceof MultipleChoiceQuestion) {
            correctIndex = ((MultipleChoiceQuestion) question).getCorrectIndex();
        }
        server.broadcast(Protocol.RESULT + ";" + nr + ";" + correctIndex + ";" + ranking());
    }

    private synchronized void startQuestion(int nr) {
        answers.clear();
        currentNr = nr;
    }

    /** Stops accepting answers and returns a copy of the answers given. */
    private synchronized Map<Player, String> closeQuestion() {
        currentNr = 0;
        return new HashMap<>(answers);
    }

    private synchronized boolean allAnswered() {
        for (Player player : players) {
            if (server.isConnected(player) && !answers.containsKey(player)) {
                return false;
            }
        }
        return true;
    }

    /** Called from a ClientHandler thread. Only the first answer per player counts. */
    synchronized void answer(Player player, int nr, String answer) {
        if (nr == currentNr && players.contains(player) && !answers.containsKey(player)) {
            answers.put(player, answer);
        }
    }

    void stop() {
        running = false;
    }

    private String questionMessage(int nr, Question question) {
        String options = "";
        if (question instanceof MultipleChoiceQuestion) {
            options = String.join("|", ((MultipleChoiceQuestion) question).getOptions());
        }
        return Protocol.QUESTION + ";" + nr + ";" + questions.size() + ";" + question.getType() + ";"
                + secondsPerQuestion + ";" + question.getText() + ";" + options;
    }

    /** "name=score|name=score", best first. */
    private String ranking() {
        List<Player> sorted = new ArrayList<>(players);
        sorted.sort((a, b) -> b.getScore() - a.getScore());
        List<String> entries = new ArrayList<>();
        for (Player player : sorted) {
            entries.add(player.getName() + "=" + player.getScore());
        }
        return String.join("|", entries);
    }
}
