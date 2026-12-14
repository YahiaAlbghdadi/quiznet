module at.fhtw.quiznet {
    requires javafx.controls;
    requires javafx.fxml;

    opens at.fhtw.quiznet.ui to javafx.fxml;

    exports at.fhtw.quiznet.client;
    exports at.fhtw.quiznet.server;
}
