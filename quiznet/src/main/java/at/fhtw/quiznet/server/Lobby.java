package at.fhtw.quiznet.server;

import at.fhtw.quiznet.model.Player;

import java.util.ArrayList;
import java.util.List;

/** Players waiting for the game; rejects duplicate names. All methods are synchronized (thread-safe). */
class Lobby {

    private final List<Player> players = new ArrayList<>();

    /** Adds the player; returns false if the name is already taken. */
    synchronized boolean join(Player player) {
        for (Player p : players) {
            if (p.getName().equalsIgnoreCase(player.getName())) {
                return false;
            }
        }
        players.add(player);
        return true;
    }

    synchronized void leave(Player player) {
        players.remove(player);
    }

    /** Returns a copy, so other threads can loop over it safely. */
    synchronized List<Player> getPlayers() {
        return new ArrayList<>(players);
    }

    synchronized int size() {
        return players.size();
    }
}
