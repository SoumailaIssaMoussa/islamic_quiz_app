package com.islamic_game.ui.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.stage.Stage;

public class InfoController {

    @FXML
    private void handleClose(ActionEvent event) {
        // Récupère uniquement la fenêtre de ce bouton (fenêtre Info)
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
