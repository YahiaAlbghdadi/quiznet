package at.fhtw.quiznet.server;

import at.fhtw.quiznet.model.EstimateQuestion;
import at.fhtw.quiznet.model.Player;
import at.fhtw.quiznet.model.Question;
import at.fhtw.quiznet.net.Protocol;
import at.fhtw.quiznet.net.QuestionMessage;
import at.fhtw.quiznet.net.ResultMessage;
import at.fhtw.quiznet.net.RoundMessage;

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
    private final PointsCalculator calculator = new PointsCalculator();

    private final Map<Player, Integer> answers = new HashMap<>();
    private final Map<Player, Long> answerTimes = new HashMap<>();
    private int currentNr = 0; // 0 = no question open
    private long questionStart;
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
        server.broadcast(new ResultMessage(ranking()));
        server.log("Spiel beendet: " + ranking());
        server.gameFinished();
    }

    private void playQuestion(int nr, Question question) throws InterruptedException {
        startQuestion(nr);
        server.log("Frage " + nr + ": " + question.getText());
        server.broadcast(new QuestionMessage(nr, question.getType(), secondsPerQuestion,
                Protocol.clean(question.getText()), question.getOptions()));

        long end = System.currentTimeMillis() + secondsPerQuestion * 1000L;
        while (running && System.currentTimeMillis() < end && !allAnswered()) {
            Thread.sleep(100);
        }
        closeQuestion();

        Map<Player, Integer> roundPoints = calculatePoints(question);
        for (Player player : players) {
            player.addPoints(roundPoints.get(player));
        }
        List<String> ranking = ranking();
        for (Player player : players) {
            server.sendTo(player, new RoundMessage(nr, roundPoints.get(player),
                    question.getCorrectAnswer(), ranking));
        }
    }

    private synchronized void startQuestion(int nr) {
        answers.clear();
        answerTimes.clear();
        questionStart = System.currentTimeMillis();
        currentNr = nr;
    }

    private synchronized void closeQuestion() {
        currentNr = 0;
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
    synchronized void answer(Player player, int nr, int answer) {
        if (nr == currentNr && players.contains(player) && !answers.containsKey(player)) {
            answers.put(player, answer);
            answerTimes.put(player, System.currentTimeMillis() - questionStart);
        }
    }

    /** Points of every player for this question, 0 for a wrong or missing answer. */
    private synchronized Map<Player, Integer> calculatePoints(Question question) {
        List<Player> winners;
        if (question instanceof EstimateQuestion) {
            winners = findClosest((EstimateQuestion) question);
        } else {
            winners = findCorrect(question);
        }

        Map<Player, Integer> result = new HashMap<>();
        for (Player player : players) {
            int points = 0;
            if (winners.contains(player)) {
                points = calculator.calculate(question.getPoints(), answerTimes.get(player),
                        secondsPerQuestion * 1000L);
            }
            result.put(player, points);
        }
        return result;
    }

    private List<Player> findCorrect(Question question) {
        List<Player> winners = new ArrayList<>();
        for (Player player : answers.keySet()) {
            if (question.checkAnswer(String.valueOf(answers.get(player)))) {
                winners.add(player);
            }
        }
        return winners;
    }

    /** Several players can win if their guesses are equally close. */
    private List<Player> findClosest(EstimateQuestion question) {
        List<Player> winners = new ArrayList<>();
        long bestDistance = Long.MAX_VALUE;
        for (Player player : answers.keySet()) {
            long distance = question.getDistance(answers.get(player));
            if (distance < bestDistance) {
                bestDistance = distance;
                winners.clear();
            }
            if (distance == bestDistance) {
                winners.add(player);
            }
        }
        return winners;
    }

    void stop() {
        running = false;
    }

    /** Entries like "Anna: 200", best first. */
    private List<String> ranking() {
        List<Player> sorted = new ArrayList<>(players);
        sorted.sort((a, b) -> b.getScore() - a.getScore());
        List<String> entries = new ArrayList<>();
        for (Player player : sorted) {
            entries.add(player.getName() + ": " + player.getScore());
        }
        return entries;
    }
}
