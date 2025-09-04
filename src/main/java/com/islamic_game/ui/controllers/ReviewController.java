package com.islamic_game.ui.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

public class ReviewController {

    @FXML
    private TextArea reviewTextArea;

    @FXML
    private Button closeButton; // Assure-toi que le bouton Close dans FXML a fx:id="closeButton"

    // Cette méthode est appelée quand l'utilisateur clique sur "Submit"
    @FXML
    private void handleSubmit() {
        String review = reviewTextArea.getText().trim();

        if (review.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Empty Review");
            alert.setHeaderText(null);
            alert.setContentText("Please write something before submitting!");
            alert.showAndWait();
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Review Submitted");
            alert.setHeaderText(null);
            alert.setContentText("Thank you for your review!");
            alert.showAndWait();

            reviewTextArea.clear();
        }
    }

    // Cette méthode ferme la fenêtre quand l'utilisateur clique sur "Close"
    @FXML
    private void handleClose(ActionEvent event) {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }
}
