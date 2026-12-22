package at.fhtw.quiznet.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

public class LobbyController {
    @FXML
    private ListView<String> playersListView;

    @FXML
    private Label statusLabel;

    private final ObservableList<String> players = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        playersListView.setItems(players);
    }

    public void setPlayers(Iterable<String> playerNames) {
        players.clear();
        for (String name : playerNames) {
            players.add(name);
        }
    }

    public void addPlayer(String playerName) {
        if (!players.contains(playerName)) {
            players.add(playerName);
        }
    }

    public void setStatus(String text) {
        statusLabel.setText(text);
    }
}
