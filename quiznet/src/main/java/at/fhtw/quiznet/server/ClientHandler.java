package at.fhtw.quiznet.server;

import at.fhtw.quiznet.model.Player;
import at.fhtw.quiznet.net.Protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** Handles the connection to one player on its own thread. */
class ClientHandler implements Runnable {

    private final Socket socket;
    private final QuizServer server;
    private final PrintWriter out;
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
        String[] parts = line.split(Protocol.SEPARATOR, -1);
        String type = parts[0];

        if (type.equals(Protocol.JOIN) && parts.length == 2) {
            handleJoin(parts[1]);
        } else if (type.equals(Protocol.ANSWER) && parts.length == 3) {
            handleAnswer(parts[1], parts[2]);
        } else {
            send(Protocol.ERROR + ";Ungültige Nachricht: " + Protocol.clean(line));
        }
    }

    private void handleJoin(String rawName) {
        if (player != null) {
            send(Protocol.ERROR + ";Bereits beigetreten");
            return;
        }
        String name = Protocol.clean(rawName);
        if (name.isEmpty() || name.length() > 20) {
            send(Protocol.ERROR + ";Name muss 1 bis 20 Zeichen lang sein");
            return;
        }
        Player newPlayer = new Player(name);
        String error = server.join(newPlayer);
        if (error != null) {
            send(Protocol.ERROR + ";" + error);
            return;
        }
        player = newPlayer;
        send(Protocol.WELCOME + ";" + name);
        server.sendPlayerList();
    }

    private void handleAnswer(String questionNr, String answer) {
        if (player == null) {
            send(Protocol.ERROR + ";Zuerst JOIN senden");
            return;
        }
        try {
            server.answer(player, Integer.parseInt(questionNr.trim()), answer);
        } catch (NumberFormatException e) {
            send(Protocol.ERROR + ";Ungültige Fragennummer");
        }
    }

    Player getPlayer() {
        return player;
    }

    /** synchronized: the game thread and this thread may send at the same time. */
    synchronized void send(String line) {
        out.println(line);
    }

    void close() {
        try {
            socket.close();
        } catch (IOException e) {
            // already closed, nothing to do
        }
    }
}
