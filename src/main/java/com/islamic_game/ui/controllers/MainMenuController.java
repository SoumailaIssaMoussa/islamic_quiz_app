package com.islamic_game.ui.controllers;



import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainMenuController {

    private void openWindow(String fxmlFile, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxmlFile));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openDocumentation() {
        openWindow("documentation.fxml", "Documentation");
    }

    @FXML
    private void openQuiz() {
        openWindow("quiz.fxml", "Quiz");
    }

    @FXML
    private void openReview() {
        openWindow("review.fxml", "Review");
    }

    @FXML
    private void openShare() {
        openWindow("share.fxml", "Share App");
    }

    @FXML
    private void openInfo() {
        openWindow("info.fxml", "Information");
    }

    @FXML
    private void handleExit() {
        System.exit(0);
    }
}

