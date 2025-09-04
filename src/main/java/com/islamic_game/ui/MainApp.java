package com.islamic_game.ui;

import com.islamic_game.database.DatabaseManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Charger la fenêtre principale
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/mainmenu.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 700, 700);
        stage.setTitle("Islamic Game");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        // 1️⃣ Créer les tables si elles n'existent pas
        DatabaseManager.createTables();

        // 2️⃣ S'assurer que la colonne 'reference' existe
        DatabaseManager.ensureReferenceColumn();

        // 3️⃣ Insérer les données (uniquement si nécessaire)
        DatabaseManager.insertAllData();

        // 4️⃣ Lancer l'application JavaFX
        launch(args);
    }
}
