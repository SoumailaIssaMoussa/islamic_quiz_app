package com.islamic_game.ui.controllers;

import com.islamic_game.database.DatabaseManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.Font;
import javafx.scene.paint.Color;
import javafx.geometry.Insets;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DocumentationController {

    @FXML
    private ListView<VBox> documentationListView;

    @FXML
    private Button backButton;

    @FXML
    public void initialize() {
        // Load "quran" category by default
        loadDocumentation("quran");
    }

    public void loadDocumentation(String category) {
        if (documentationListView == null) {
            System.err.println("❌ ERROR: documentationListView is not linked to the FXML!");
            return;
        }

        documentationListView.getItems().clear();

        String sql = "SELECT title, content, reference FROM documentation WHERE category = ?";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Keep category mapping (example for Ramadan if needed)
            String dbCategory = category.equalsIgnoreCase("ramadan") ? "ramadan" : category;
            pstmt.setString(1, dbCategory);

            ResultSet rs = pstmt.executeQuery();

            boolean hasResults = false;

            while (rs.next()) {
                hasResults = true;

                String title = rs.getString("title");
                String content = rs.getString("content");
                String reference = rs.getString("reference");

                VBox card = new VBox(5);
                card.setPadding(new Insets(10));
                card.setStyle(
                        "-fx-background-color: #ffffff;" +
                                "-fx-background-radius: 10;" +
                                "-fx-border-radius: 10;" +
                                "-fx-border-color: #e0e0e0;" +
                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 6, 0.3, 0, 2);"
                );

                Label titleLabel = new Label("📖 " + title);
                titleLabel.setFont(Font.font("Segoe UI Semibold", 16));
                titleLabel.setTextFill(Color.web("#2c3e50"));

                Text contentText = new Text(content);
                contentText.setWrappingWidth(550);
                contentText.setStyle("-fx-font-size: 14px; -fx-font-family: 'Segoe UI'; -fx-fill: #34495e;");

                Label refLabel = new Label(reference != null && !reference.isEmpty() ? "🔗 Reference: " + reference : "");
                refLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px; -fx-font-style: italic;");

                card.getChildren().addAll(titleLabel, contentText, refLabel);

                documentationListView.getItems().add(card);
            }

            if (!hasResults) {
                VBox emptyCard = new VBox();
                emptyCard.setPadding(new Insets(10));
                Label emptyLabel = new Label("No documentation available for this category.");
                emptyLabel.setFont(Font.font("Segoe UI", 14));
                emptyCard.getChildren().add(emptyLabel);
                documentationListView.getItems().add(emptyCard);
            }

        } catch (SQLException e) {
            System.err.println("⚠ Error while loading documentation for category: " + category);
            e.printStackTrace();
        }
    }

    // Back button handler
    @FXML
    private void handleBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainMenu.fxml"));
            VBox root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root); // <-- replace the existing root

        } catch (Exception e) {
            System.err.println("⚠ Unable to return to the main menu.");
            e.printStackTrace();
        }
    }

    // Category handlers
    @FXML private void showQuran() { loadDocumentation("quran"); }
    @FXML private void showRamadan() { loadDocumentation("ramadan"); }
    @FXML private void showPrayer() { loadDocumentation("prayer"); }
    @FXML private void showProphets() { loadDocumentation("prophets"); }
    @FXML private void showBelief() { loadDocumentation("belief"); }
}
