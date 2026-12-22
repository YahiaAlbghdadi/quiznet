package at.fhtw.quiznet.server;

import at.fhtw.quiznet.model.Player;
import at.fhtw.quiznet.net.AnswerMessage;
import at.fhtw.quiznet.net.ErrorMessage;
import at.fhtw.quiznet.net.JoinMessage;
import at.fhtw.quiznet.net.Message;
import at.fhtw.quiznet.net.MessageParser;
import at.fhtw.quiznet.net.Protocol;
import at.fhtw.quiznet.net.WelcomeMessage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** Handles the connection to one player on its own thread. */
class ClientHandler implements Runnable {

    private static final int MAX_NAME_LENGTH = 20;

    private final Socket socket;
    private final QuizServer server;
    private final PrintWriter out;
    private final MessageParser parser = new MessageParser();
    private volatile Player player; // null until JOIN was accepted

    ClientHandler(Socket socket, QuizServer server) throws IOException {
        this.socket = socket;
        this.server = server;
        this.out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                handle(line);
            }
        } catch (IOException e) {
            server.log("Verbindung unterbrochen: " + e.getMessage());
        } finally {
            close();
            server.removeClient(this);
        }
    }

    private void handle(String line) {
        Message message;
        try {
            message = parser.parse(line);
        } catch (IllegalArgumentException e) {
            sendError("Ungültige Nachricht: " + e.getMessage());
            return;
        }

        if (message instanceof JoinMessage) {
            JoinMessage join = (JoinMessage) message;
            handleJoin(join.getPlayerName());
        } else if (message instanceof AnswerMessage) {
            handleAnswer((AnswerMessage) message);
        } else {
            sendError("Unerwartete Nachricht: " + message.getType());
        }
    }

    private void handleJoin(String rawName) {
        if (player != null) {
            sendError("Bereits beigetreten");
            return;
        }
        String name = rawName.trim();
        if (name.isEmpty() || name.length() > MAX_NAME_LENGTH) {
            sendError("Name muss 1 bis " + MAX_NAME_LENGTH + " Zeichen lang sein");
            return;
        }
        Player newPlayer = new Player(name);
        String error = server.join(newPlayer);
        if (error != null) {
            sendError(error);
            return;
        }
        // WELCOME has to be the first message, broadcasts only reach clients with a player
        send(new WelcomeMessage(name));
        player = newPlayer;
        server.sendPlayerList();
    }

    private void handleAnswer(AnswerMessage message) {
        if (player == null) {
            sendError("Zuerst JOIN senden");
            return;
        }
        server.answer(player, message.getQuestionNr(), message.getAnswerIndex());
    }

    Player getPlayer() {
        return player;
    }

    /** synchronized: the game thread and this thread may send at the same time. */
    synchronized void send(Message message) {
        out.println(message.encode());
    }

    private void sendError(String text) {
        send(new ErrorMessage(Protocol.clean(text)));
    }

    void close() {
        try {
            socket.close();
        } catch (IOException e) {
            server.log("Socket konnte nicht geschlossen werden: " + e.getMessage());
        }
    }
}
