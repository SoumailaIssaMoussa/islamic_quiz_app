package com.islamic_game.ui.controllers;

import com.islamic_game.database.DatabaseManager;
import javafx.animation.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Random;

public class SplashScreenApp extends Application {

    private static final int SPLASH_DELAY = 12; // Durée totale avant transition
    private static final int STAR_COUNT = 30;

    @Override
    public void start(Stage stage) throws Exception {

        StackPane splashRoot = new StackPane();
        splashRoot.setStyle("-fx-background-color: linear-gradient(to bottom, #0d1b3d, #1a2c6d);");

        // 🌟 Étoiles en arrière-plan
        Pane starsPane = new Pane();
        splashRoot.getChildren().add(starsPane);
        addStars(starsPane);

        // Titre principal
        Text title = new Text("Islamic Game");
        title.setFill(Color.GOLD);
        title.setFont(Font.font("Scheherazade", 60));
        title.setEffect(new DropShadow(15, Color.BLACK));

        // Slogan arabe
        Text sloganAr = new Text("اللعب و التعلم في نور الإسلام");
        sloganAr.setFill(Color.WHITE);
        sloganAr.setFont(Font.font("Scheherazade", 36));
        sloganAr.setTranslateY(100); // Remonté

        splashRoot.getChildren().addAll(title, sloganAr);

        // Messages flottants (ticker)
        String[] messages = {
                "FREE PALESTINE ✊",
                "تعلم القرآن بطريقة ممتعة",
                "مغامرة جديدة في انتظارك"
        };
        Pane tickerPane = new Pane();
        tickerPane.setPrefHeight(60);
        tickerPane.setTranslateY(180); // Remonté pour éviter chevauchement
        splashRoot.getChildren().add(tickerPane);

        double sceneWidth = 800;

        for (int i = 0; i < messages.length; i++) {
            Text msg = new Text(messages[i]);
            msg.setFill(i == 0 ? Color.RED : Color.LIGHTBLUE);
            msg.setFont(Font.font("Arial", 30));
            msg.setTranslateY(i * 30);
            tickerPane.getChildren().add(msg);

            boolean isSpecial = i == 0; // FREE PALESTINE ✊
            animateTickerWithPauseAndHighlight(msg, sceneWidth, isSpecial);
        }

        Scene splashScene = new Scene(splashRoot, 800, 650);
        stage.setScene(splashScene);
        stage.setTitle("Islamic Game - Splash");
        stage.show();

        // Animations titre et slogan arabe
        FadeTransition fadeTitle = new FadeTransition(Duration.seconds(1.5), title);
        fadeTitle.setFromValue(0.0);
        fadeTitle.setToValue(1.0);

        FadeTransition fadeSloganAr = new FadeTransition(Duration.seconds(1.5), sloganAr);
        fadeSloganAr.setFromValue(0.0);
        fadeSloganAr.setToValue(1.0);

        ScaleTransition zoomTitle = new ScaleTransition(Duration.seconds(SPLASH_DELAY), title);
        zoomTitle.setFromX(1.0);
        zoomTitle.setFromY(1.0);
        zoomTitle.setToX(1.1);
        zoomTitle.setToY(1.1);

        TranslateTransition swingSloganAr = new TranslateTransition(Duration.seconds(2), sloganAr);
        swingSloganAr.setByX(15);
        swingSloganAr.setAutoReverse(true);
        swingSloganAr.setCycleCount(Animation.INDEFINITE);

        fadeTitle.play();
        fadeSloganAr.play();
        zoomTitle.play();
        swingSloganAr.play();

        // Pause avant transition vers menu principal
        PauseTransition delay = new PauseTransition(Duration.seconds(SPLASH_DELAY));
        delay.setOnFinished(event -> showMainMenu(stage, splashRoot));
        delay.play();
    }

    private void animateTickerWithPauseAndHighlight(Text msg, double sceneWidth, boolean isSpecial) {
        double msgWidth = msg.getLayoutBounds().getWidth();
        double centerX = (sceneWidth - msgWidth) / 2;

        // Animation vers le centre
        TranslateTransition moveToCenter = new TranslateTransition(Duration.seconds(12), msg);
        moveToCenter.setFromX(sceneWidth);
        moveToCenter.setToX(centerX);
        moveToCenter.setInterpolator(Interpolator.LINEAR);

        // Pause au centre
        PauseTransition pause = new PauseTransition(Duration.seconds(isSpecial ? 4 : 1));

        SequentialTransition pauseWithEffect;
        if (isSpecial) {
            // Scintillement lumineux
            FillTransition glow = new FillTransition(Duration.seconds(0.5), msg, Color.RED, Color.ORANGE);
            glow.setAutoReverse(true);
            glow.setCycleCount(6);

            pauseWithEffect = new SequentialTransition(pause, glow);
        } else {
            // Petit rebond
            ScaleTransition bounce = new ScaleTransition(Duration.seconds(0.6), msg);
            bounce.setFromX(1.0);
            bounce.setFromY(1.0);
            bounce.setToX(1.05);
            bounce.setToY(1.05);
            bounce.setAutoReverse(true);
            bounce.setCycleCount(3);

            pauseWithEffect = new SequentialTransition(pause, bounce);
        }

        // Animation pour sortir à gauche
        TranslateTransition moveOut = new TranslateTransition(Duration.seconds(12), msg);
        moveOut.setFromX(centerX);
        moveOut.setToX(-sceneWidth - msgWidth);
        moveOut.setInterpolator(Interpolator.LINEAR);

        SequentialTransition seq = new SequentialTransition(moveToCenter, pauseWithEffect, moveOut);
        seq.setCycleCount(Animation.INDEFINITE);
        seq.play();
    }

    private void addStars(Pane pane) {
        Random random = new Random();
        for (int i = 0; i < STAR_COUNT; i++) {
            Circle star = new Circle(2, Color.WHITE);
            star.setOpacity(random.nextDouble() * 0.8 + 0.2);
            star.setTranslateX(random.nextDouble() * 800 - 400);
            star.setTranslateY(random.nextDouble() * 600 - 300);

            FadeTransition twinkle = new FadeTransition(Duration.seconds(random.nextDouble() * 2 + 1), star);
            twinkle.setFromValue(0.1);
            twinkle.setToValue(1.0);
            twinkle.setAutoReverse(true);
            twinkle.setCycleCount(Animation.INDEFINITE);
            twinkle.play();

            pane.getChildren().add(star);
        }
    }

    private void showMainMenu(Stage stage, StackPane splashRoot) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/mainmenu.fxml"));
            Parent mainRoot = fxmlLoader.load();

            // Forcer le fond du main menu (évite l'effet blanc)
            mainRoot.setStyle("-fx-background-color: linear-gradient(to bottom, #0d1b3d, #1a2c6d);");

            Scene scene = stage.getScene();
            StackPane container = new StackPane(splashRoot, mainRoot);
            scene.setRoot(container);

            // Le main menu commence invisible et décalé
            mainRoot.setOpacity(0);
            mainRoot.setTranslateX(scene.getWidth());

            FadeTransition fadeInMain = new FadeTransition(Duration.seconds(1), mainRoot);
            fadeInMain.setFromValue(0.0);
            fadeInMain.setToValue(1.0);

            TranslateTransition slideInMain = new TranslateTransition(Duration.seconds(1), mainRoot);
            slideInMain.setFromX(scene.getWidth());
            slideInMain.setToX(0);

            ParallelTransition transition = new ParallelTransition(fadeInMain, slideInMain);

            transition.setOnFinished(ev -> container.getChildren().remove(splashRoot));
            transition.play();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        DatabaseManager.createTables();
        DatabaseManager.ensureReferenceColumn();
        DatabaseManager.insertAllData();
        launch(args);
    }
}
