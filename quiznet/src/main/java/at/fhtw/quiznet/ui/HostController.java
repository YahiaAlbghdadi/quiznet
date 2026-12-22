package at.fhtw.quiznet.ui;

import at.fhtw.quiznet.model.Question;
import at.fhtw.quiznet.model.QuestionFormatException;
import at.fhtw.quiznet.model.QuestionLoader;
import at.fhtw.quiznet.net.Protocol;
import at.fhtw.quiznet.server.QuizServer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Controller for host-view.fxml: start the server, load questions, show players, start the game. */
public class HostController implements QuizServer.Listener {

    @FXML private TextField portField;
    @FXML private Button serverButton;
    @FXML private Label serverStatusLabel;
    @FXML private Label questionsLabel;
    @FXML private Label playersLabel;
    @FXML private ListView<String> playersList;
    @FXML private TextArea logArea;
    @FXML private Button startGameButton;

    private QuizServer server;                         // null = server not running
    private List<Question> questions = new ArrayList<>();

    @FXML
    private void initialize() {
        portField.setText(String.valueOf(Protocol.DEFAULT_PORT));
        updateButtons();
    }

    @FXML
    private void onToggleServer() {
        if (server != null) {
            shutdown();
            return;
        }
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            serverStatusLabel.setText("Port muss eine Zahl sein");
            return;
        }
        if (port < 1 || port > 65535) {
            serverStatusLabel.setText("Port muss zwischen 1 und 65535 liegen");
            return;
        }
        try {
            server = new QuizServer(this);
            server.start(port);
            serverStatusLabel.setText("Server läuft auf Port " + port);
        } catch (IOException e) {
            server = null;
            serverStatusLabel.setText("Start fehlgeschlagen: " + e.getMessage());
        }
        updateButtons();
    }

    @FXML
    private void onLoadQuestions() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Fragenkatalog öffnen");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV-Dateien", "*.csv"));
        File folder = new File("questions");
        if (folder.isDirectory()) {
            chooser.setInitialDirectory(folder);
        }
        File file = chooser.showOpenDialog(questionsLabel.getScene().getWindow());
        if (file == null) {
            return; // dialog cancelled
        }

        try {
            questions = new QuestionLoader().load(file.toPath());
            questionsLabel.setText(questions.size() + " Fragen aus " + file.getName() + " geladen");
        } catch (QuestionFormatException e) {
            questions = new ArrayList<>();
            questionsLabel.setText("Fehler in " + file.getName() + ": " + e.getMessage());
        } catch (IOException e) {
            questions = new ArrayList<>();
            questionsLabel.setText("Datei konnte nicht gelesen werden: " + e.getMessage());
        }
        updateButtons();
    }

    @FXML
    private void onStartGame() {
        try {
            server.startGame(questions);
        } catch (IllegalStateException e) {
            log("Spiel kann nicht gestartet werden: " + e.getMessage());
        }
        updateButtons();
    }

    /** Stops the server; also called when the window is closed. */
    public void shutdown() {
        if (server == null) {
            return;
        }
        server.stop();
        server = null;
        serverStatusLabel.setText("Server gestoppt");
        playersList.getItems().clear();
        playersLabel.setText("Spieler (0)");
        updateButtons();
    }

    private void updateButtons() {
        boolean running = server != null;
        serverButton.setText(running ? "Server stoppen" : "Server starten");
        portField.setDisable(running);
        boolean canStart = running && !server.isGameRunning()
                && !questions.isEmpty() && !playersList.getItems().isEmpty();
        startGameButton.setDisable(!canStart);
    }

    // ---- QuizServer.Listener: called from server threads, so GUI changes go through Platform.runLater ----

    @Override
    public void playersChanged(List<String> playerNames) {
        Platform.runLater(() -> {
            playersList.getItems().setAll(playerNames);
            playersLabel.setText("Spieler (" + playerNames.size() + ")");
            updateButtons();
        });
    }

    @Override
    public void log(String message) {
        Platform.runLater(() -> logArea.appendText(message + "\n"));
    }

    @Override
    public void gameFinished() {
        Platform.runLater(this::updateButtons);
    }
}
