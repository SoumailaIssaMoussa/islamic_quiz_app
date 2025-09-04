package com.islamic_game.ui.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.Stage;

public class ShareController {

    @FXML
    private TextField shareLinkField;

    @FXML
    public void initialize() {
        // Lien par défaut
        shareLinkField.setText("https://www.example.com/IslamicGame");
    }

    @FXML
    private void handleCopyLink() {
        String link = shareLinkField.getText();
        if (link != null && !link.isBlank()) {
            Clipboard clipboard = Clipboard.getSystemClipboard();
            ClipboardContent content = new ClipboardContent();
            content.putString(link);
            clipboard.setContent(content);

            System.out.println("✅ Link copied to clipboard: " + link);
        } else {
            System.out.println("⚠️ No link to copy.");
        }


    }

    @FXML
    private void handleClose(ActionEvent event) {
        // Ferme uniquement la fenêtre Share
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
