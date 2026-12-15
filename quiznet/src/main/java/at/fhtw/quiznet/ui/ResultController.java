package at.fhtw.quiznet.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

public class ResultController {
    @FXML
    private Label titleLabel;

    @FXML
    private ListView<String> scoreboardListView;

    private final ObservableList<String> entries = FXCollections.observableArrayList();
    private Runnable onBackToConnect;

    @FXML
    public void initialize() {
        scoreboardListView.setItems(entries);
    }

    public void setOnBackToConnect(Runnable onBackToConnect) {
        this.onBackToConnect = onBackToConnect;
    }

    public void setResults(String title, Iterable<String> rankings) {
        titleLabel.setText(title);
        entries.clear();
        for (String item : rankings) {
            entries.add(item);
        }
    }

    @FXML
    private void onBack() {
        if (onBackToConnect != null) {
            onBackToConnect.run();
        }
    }
}
