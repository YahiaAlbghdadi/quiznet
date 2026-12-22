package at.fhtw.quiznet.server;

import at.fhtw.quiznet.model.Player;
import at.fhtw.quiznet.model.Question;
import at.fhtw.quiznet.net.Message;
import at.fhtw.quiznet.net.PlayersMessage;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** TCP server: accepts players and starts a ClientHandler thread per connection. */
public class QuizServer {

    /** Callbacks for the host GUI. They are called from server threads, not the JavaFX thread. */
    public interface Listener {
        void playersChanged(List<String> playerNames);

        void log(String message);

        void gameFinished();
    }

    private final Lobby lobby = new Lobby();
    // CopyOnWriteArrayList: several threads add/remove/loop at the same time
    private final List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private final Listener listener;
    private final int secondsPerQuestion;
    private final int pauseMillis;

    private ServerSocket serverSocket;
    private volatile GameSession session; // null = no game running

    public QuizServer(Listener listener) {
        this(listener, 20, 3000);
    }

    public QuizServer(Listener listener, int secondsPerQuestion, int pauseMillis) {
        this.listener = listener;
        this.secondsPerQuestion = secondsPerQuestion;
        this.pauseMillis = pauseMillis;
    }

    /** Opens the server socket and accepts players on a background thread. Port 0 = any free port. */
    public void start(int port) throws IOException {
        serverSocket = new ServerSocket(port);
        Thread acceptThread = new Thread(this::acceptLoop);
        acceptThread.setDaemon(true);
        acceptThread.start();
        log("Server gestartet auf Port " + serverSocket.getLocalPort());
    }

    private void acceptLoop() {
        while (!serverSocket.isClosed()) {
            try {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket, this);
                clients.add(handler);
                Thread thread = new Thread(handler);
                thread.setDaemon(true);
                thread.start();
                log("Neue Verbindung von " + socket.getInetAddress().getHostAddress());
            } catch (IOException e) {
                // accept() throws when stop() closes the server socket -> loop ends
            }
        }
    }

    public int getPort() {
        return serverSocket.getLocalPort();
    }

    public boolean isGameRunning() {
        return session != null;
    }

    /** Starts the game with all players currently in the lobby. */
    public synchronized void startGame(List<Question> questions) {
        if (session != null) {
            throw new IllegalStateException("Es läuft bereits ein Spiel");
        }
        if (questions.isEmpty()) {
            throw new IllegalStateException("Keine Fragen geladen");
        }
        if (lobby.size() == 0) {
            throw new IllegalStateException("Keine Spieler in der Lobby");
        }
        session = new GameSession(this, questions, lobby.getPlayers(), secondsPerQuestion, pauseMillis);
        Thread gameThread = new Thread(session);
        gameThread.setDaemon(true);
        gameThread.start();
    }

    /** Closes the server socket and all client connections. */
    public void stop() {
        if (session != null) {
            session.stop();
        }
        try {
            serverSocket.close();
        } catch (IOException e) {
            // closing anyway
        }
        for (ClientHandler client : clients) {
            client.close();
        }
        log("Server gestoppt");
    }

    // ---- called by ClientHandler and GameSession ----

    /** Returns null if the player may join, otherwise the error text. synchronized together with startGame(). */
    synchronized String join(Player player) {
        if (session != null) {
            return "Das Spiel läuft bereits";
        }
        if (!lobby.join(player)) {
            return "Der Name " + player.getName() + " ist bereits vergeben";
        }
        log(player.getName() + " ist beigetreten");
        return null;
    }

    void answer(Player player, int questionNr, int answer) {
        GameSession current = session;
        if (current != null) {
            current.answer(player, questionNr, answer);
        }
    }

    void removeClient(ClientHandler handler) {
        clients.remove(handler);
        Player player = handler.getPlayer();
        if (player != null) {
            lobby.leave(player);
            log(player.getName() + " hat das Spiel verlassen");
            sendPlayerList();
        }
    }

    boolean isConnected(Player player) {
        for (ClientHandler client : clients) {
            if (client.getPlayer() == player) {
                return true;
            }
        }
        return false;
    }

    void sendTo(Player player, Message message) {
        for (ClientHandler client : clients) {
            if (client.getPlayer() == player) {
                client.send(message);
            }
        }
    }

    /** Sends a message to every player that has joined. */
    void broadcast(Message message) {
        for (ClientHandler client : clients) {
            if (client.getPlayer() != null) {
                client.send(message);
            }
        }
    }

    /** Sends the current lobby to all players and the host GUI. */
    void sendPlayerList() {
        List<String> names = new ArrayList<>();
        for (Player player : lobby.getPlayers()) {
            names.add(player.getName());
        }
        broadcast(new PlayersMessage(names));
        if (listener != null) {
            listener.playersChanged(names);
        }
    }

    void gameFinished() {
        session = null;
        if (listener != null) {
            listener.gameFinished();
        }
    }

    void log(String message) {
        if (listener != null) {
            listener.log(message);
        }
    }
}
