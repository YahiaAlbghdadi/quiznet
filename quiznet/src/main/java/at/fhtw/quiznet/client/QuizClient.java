package at.fhtw.quiznet.client;

import at.fhtw.quiznet.net.Message;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import javafx.application.Platform;

public class QuizClient {
    private static final int CONNECT_TIMEOUT_MS = 4000;

    private Socket socket;
    private BufferedWriter writer;
    private volatile boolean running;

    // Runs connection setup off the JavaFX application thread.
    // All callbacks are called on the JavaFX thread.
    public void connect(
            String host,
            int port,
            Consumer<String> onMessage,
            Consumer<String> onError,
            Runnable onConnected) {
        Thread connectThread = new Thread(() -> {
            try {
                Socket newSocket = new Socket();
                newSocket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
                socket = newSocket;
                writer = new BufferedWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
                running = true;
                Platform.runLater(onConnected);
                startReaderThread(onMessage, onError);
            } catch (UnknownHostException e) {
                Platform.runLater(() -> onError.accept("Unknown host: " + host));
            } catch (SocketTimeoutException e) {
                Platform.runLater(() -> onError.accept("Connection timed out."));
            } catch (IOException e) {
                Platform.runLater(() -> onError.accept("Server unreachable: " + e.getMessage()));
            } catch (IllegalArgumentException e) {
                // thrown by InetSocketAddress for a port outside 0-65535
                Platform.runLater(() -> onError.accept("Invalid port: " + port));
            }
        }, "quiz-client-connect");
        connectThread.setDaemon(true);
        connectThread.start();
    }

    // Listens for incoming lines on a dedicated background thread.
    private void startReaderThread(Consumer<String> onMessage, Consumer<String> onError) {
        Socket mySocket = socket; // the reader only ever closes its own socket, never a newer one
        Thread readerThread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(mySocket.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while (running && (line = reader.readLine()) != null) {
                    String received = line;
                    Platform.runLater(() -> onMessage.accept(received));
                }
                if (running) {
                    // readLine() returned null: the server closed the connection
                    Platform.runLater(() -> onError.accept("The server closed the connection."));
                }
            } catch (IOException e) {
                if (running) {
                    Platform.runLater(() -> onError.accept("Connection lost: " + e.getMessage()));
                }
            } finally {
                try {
                    mySocket.close();
                } catch (IOException ignored) {
                }
            }
        }, "quiz-client-reader");
        readerThread.setDaemon(true);
        readerThread.start();
    }

    public synchronized void send(Message message) throws IOException {
        if (writer == null || socket == null || socket.isClosed()) {
            throw new IOException("No active server connection.");
        }
        writer.write(message.encode());
        writer.newLine();
        writer.flush();
    }

    public void disconnect() {
        running = false;
        if (socket != null && !socket.isClosed()) {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }
}
