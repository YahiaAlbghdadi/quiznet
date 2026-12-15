package at.fhtw.quiznet.ui;

import at.fhtw.quiznet.client.ClientApp;
import at.fhtw.quiznet.client.ConnectionSettings;
import at.fhtw.quiznet.client.QuizClient;
import at.fhtw.quiznet.net.JoinMessage;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class ConnectController {
    @FXML
    private TextField hostField;

    @FXML
    private TextField portField;

    @FXML
    private TextField nameField;

    @FXML
    private Button connectButton;

    @FXML
    private Label statusLabel;

    private final ConnectionSettings settings = new ConnectionSettings();
    private ClientApp app;
    private QuizClient client;

    public void init(ClientApp app, QuizClient client) {
        this.app = app;
        this.client = client;
    }

    @FXML
    public void initialize() {
        try {
            settings.load();
        } catch (IOException e) {
            statusLabel.setText("Failed to load connection settings.");
        }
        hostField.setText(settings.getHost());
        portField.setText(String.valueOf(settings.getPort()));
        nameField.setText(settings.getPlayerName());
    }

    @FXML
    private void onConnect() {
        String host = hostField.getText().trim();
        String name = nameField.getText().trim();
        int port;

        if (host.isEmpty() || name.isEmpty()) {
            statusLabel.setText("Please enter host and player name.");
            return;
        }

        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            statusLabel.setText("Invalid port number.");
            return;
        }

        settings.setHost(host);
        settings.setPort(port);
        settings.setPlayerName(name);
        try {
            settings.save();
        } catch (IOException e) {
            statusLabel.setText("Failed to save connection settings.");
        }

        connectButton.setDisable(true);
        statusLabel.setText("Connecting...");

        client.connect(
                host,
                port,
                line -> app.handleServerLine(line),
                err -> {
                    connectButton.setDisable(false);
                    statusLabel.setText(err);
                },
                () -> {
                    try {
                        app.showLobbyView();
                        client.send(new JoinMessage(name));
                    } catch (IOException e) {
                        connectButton.setDisable(false);
                        statusLabel.setText("Failed to join lobby: " + e.getMessage());
                    }
                });
    }
}
