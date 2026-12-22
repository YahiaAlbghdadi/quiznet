package at.fhtw.quiznet.model;

/** A connected player with name and score. Score updates may come from several threads. */
public class Player {

    private final String name;
    private int score;

    public Player(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name darf nicht leer sein");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    public synchronized int getScore() {
        return score;
    }

    public synchronized void addPoints(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Punkte dürfen nicht negativ sein");
        }
        score += points;
    }

    public synchronized void resetScore() {
        score = 0;
    }

    @Override
    public String toString() {
        return name + " (" + getScore() + ")";
    }
}
