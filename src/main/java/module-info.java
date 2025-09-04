module com.islamic_game {
    // JavaFX modules
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    // Bibliothèques tierces
    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires java.sql;

    // --- Packages pour FXML ---
    opens com.islamic_game.ui to javafx.fxml;
    opens com.islamic_game.ui.controllers to javafx.fxml;

    // --- Packages pour le modèle ---
    opens com.islamic_game.model to javafx.base;

    // --- Exports pour utilisation dans tout le projet ---
    exports com.islamic_game.ui;
    exports com.islamic_game.ui.controllers;
    exports com.islamic_game.model;
}
