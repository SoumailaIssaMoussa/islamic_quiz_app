package com.islamic_game.ui.controllers;

import com.islamic_game.database.DatabaseManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizController {

    // ------------ UI Sections (on/off) ------------
    @FXML private VBox categoryPane;
    @FXML private VBox levelPane;
    @FXML private VBox quizPane;

    // ------------ Category Buttons ------------
    @FXML private Button quranBtn, ramadanBtn, prayerBtn, prophetsBtn, beliefBtn;

    // ------------ Level Buttons ------------
    @FXML private Button level1Btn, level2Btn, level3Btn, level4Btn, level5Btn;
    @FXML private Button backToCategoriesBtn;
    @FXML private Button backToMainMenuBtn; // back to main menu button

    // ------------ Quiz Area ------------
    @FXML private Label questionLabel, progressLabel, scoreLabel, wrongLabel, timerLabel;
    @FXML private Button option1, option2, option3, option4;
    @FXML private Button nextButton, backToLevelsBtn;

    private List<Question> questions = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int score = 0, wrong = 0;
    private boolean answered = false;

    private String category = "quran";
    private int level = 1;
    private final int maxLevel = 5;
    private final double passingScorePercent = 70.0;

    private Timeline timer;
    private int timePerQuestion = 20;
    private int timeLeft;

    private int unlockedLevel = 1;

    @FXML
    public void initialize() {
        DatabaseManager.ensureResultsTable();
        ensureProgressTable(); // ✅ create progress table if needed
        showCategories();

        try {
            String css = getClass().getResource("/fxml/styles/quiz.css").toExternalForm();
            categoryPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
                if (newScene != null) {
                    newScene.getStylesheets().add(css);
                }
            });
        } catch (Exception e) {
            System.out.println("❌ Error loading CSS: " + e.getMessage());
        }
    }

    // ==================== Navigation ====================
    private void showCategories() {
        categoryPane.setVisible(true);
        levelPane.setVisible(false);
        quizPane.setVisible(false);
    }

    private void showLevels() {
        categoryPane.setVisible(false);
        levelPane.setVisible(true);
        quizPane.setVisible(false);
        unlockedLevel = getUnlockedLevel(category); // ✅ read from DB
        updateLevelButtons();
    }

    private void showQuiz() {
        categoryPane.setVisible(false);
        levelPane.setVisible(false);
        quizPane.setVisible(true);
    }

    // ============ Category Selection ============
    @FXML private void selectQuran()    { switchCategory("quran"); }
    @FXML private void selectRamadan()  { switchCategory("ramadan"); }
    @FXML private void selectPrayer()   { switchCategory("prayer"); }
    @FXML private void selectProphets() { switchCategory("prophets"); }
    @FXML private void selectBelief()   { switchCategory("belief"); }

    private void switchCategory(String cat) {
        category = cat;
        score = 0; wrong = 0; currentQuestionIndex = 0;
        showLevels();
    }

    // ============ Level Selection ============
    @FXML private void startLevel1() { startLevel(1); }
    @FXML private void startLevel2() { startLevel(2); }
    @FXML private void startLevel3() { startLevel(3); }
    @FXML private void startLevel4() { startLevel(4); }
    @FXML private void startLevel5() { startLevel(5); }

    private void startLevel(int lvl) {
        if (lvl > unlockedLevel) return;
        this.level = lvl;
        score = 0; wrong = 0; currentQuestionIndex = 0;
        loadQuestions(category, level);
        Collections.shuffle(questions);
        showQuiz();
        showQuestion();
    }

    // ============ Back Navigation ============
    @FXML private void backToCategories() {
        stopTimer();
        showCategories();
    }

    @FXML private void backToLevels() {
        stopTimer();
        showLevels();
    }

    @FXML private void backToMainMenu() {
        try {
            Stage stage = (Stage) categoryPane.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainMenu.fxml"));
            Scene scene = new Scene(loader.load());
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ============ Load Questions ============
    private void loadQuestions(String category, int level) {
        questions.clear();
        String sql = "SELECT question_text, option1, option2, option3, option4, correct_option " +
                "FROM questions WHERE category = ? AND level = ? ORDER BY RANDOM() LIMIT 5";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, category);
            pstmt.setInt(2, level);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                List<String> opts = new ArrayList<>();
                opts.add(rs.getString("option1"));
                opts.add(rs.getString("option2"));
                opts.add(rs.getString("option3"));
                opts.add(rs.getString("option4"));

                int correct = rs.getInt("correct_option");
                questions.add(new Question(rs.getString("question_text"), opts, correct));
            }

        } catch (Exception e) {
            e.printStackTrace();
            questionLabel.setText("Error while loading questions.");
        }
    }

    // ============ Show Question ============
    private void showQuestion() {
        if (currentQuestionIndex >= questions.size()) { endQuiz(); return; }
        Question q = questions.get(currentQuestionIndex);
        questionLabel.setText("Level " + level + " - " + q.text);
        progressLabel.setText("Question " + (currentQuestionIndex + 1) + "/" + questions.size());
        q.shuffleOptions();
        option1.setText(q.options.get(0));
        option2.setText(q.options.get(1));
        option3.setText(q.options.get(2));
        option4.setText(q.options.get(3));
        resetButtonStyles();
        enableButtons(true);
        answered = false;
        nextButton.setDisable(true);
        scoreLabel.setText("Score: " + score);
        wrongLabel.setText("Mistakes: " + wrong);
        startTimer();
    }

    // ============ Answer Handling ============
    @FXML private void handleOption1() { handleOption(option1, 1); }
    @FXML private void handleOption2() { handleOption(option2, 2); }
    @FXML private void handleOption3() { handleOption(option3, 3); }
    @FXML private void handleOption4() { handleOption(option4, 4); }

    private void handleOption(Button btn, int selectedIndex) {
        if (answered) return;
        stopTimer();
        checkAnswer(selectedIndex, btn);
        answered = true;
        nextButton.setDisable(false);
    }

    private void checkAnswer(int selected, Button btn) {
        Question q = questions.get(currentQuestionIndex);
        if (q.isCorrect(selected)) {
            score++;
            btn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        } else {
            wrong++;
            btn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        }
        enableButtons(false);
    }

    @FXML private void handleNext() {
        currentQuestionIndex++;
        showQuestion();
    }

    // ============ Timer ============
    private void startTimer() {
        stopTimer();
        timeLeft = timePerQuestion;
        timerLabel.setText("Time: " + timeLeft + "s");
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            timeLeft--;
            timerLabel.setText("Time: " + timeLeft + "s");
            if (timeLeft <= 0 && !answered) {
                stopTimer();
                wrong++;
                wrongLabel.setText("Mistakes: " + wrong);
                // ✅ Highlight the correct answer as well
                Question q = questions.get(currentQuestionIndex);
                highlightCorrectAnswer(q.correctOptionIndex);
                enableButtons(false);
                nextButton.setDisable(false);
                answered = true;
                questionLabel.setText(questionLabel.getText() + "\n(Time is up)");
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }
    // ✅ Utility function: highlights the correct answer
    private void highlightCorrectAnswer(int correctIndex) {
        Button[] btns = { option1, option2, option3, option4 };
        if (correctIndex >= 0 && correctIndex < btns.length) {
            btns[correctIndex].setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        }
    }
    private void stopTimer() { if (timer != null) timer.stop(); }

    // ============ End Quiz ============
    private void endQuiz() {
        stopTimer();
        int totalQuestions = questions.size();
        double percent = totalQuestions > 0 ? (score * 100.0) / totalQuestions : 0;

        if (percent >= passingScorePercent) {
            questionLabel.setText("✅ Congratulations! Level " + level + " passed!");
            if (level < maxLevel) {
                // 1) unlock next level in memory
                unlockedLevel = Math.max(unlockedLevel, level + 1);
                // 2) persist in DB
                saveUnlockedLevel(category, unlockedLevel);
                // 3) automatically go to the next level after a short pause
                Timeline goNext = new Timeline(new KeyFrame(Duration.seconds(1.2), e -> startLevel(level + 1)));
                goNext.setCycleCount(1);
                goNext.play();
            } else {
                // last level: message then return to levels grid
                Timeline back = new Timeline(new KeyFrame(Duration.seconds(1.5), e -> showLevels()));
                back.setCycleCount(1);
                back.play();
            }
        } else {
            questionLabel.setText("❌ Level " + level + " failed.\nScore: " + score + "/" + totalQuestions);
            Timeline back = new Timeline(new KeyFrame(Duration.seconds(1.5), e -> showLevels()));
            back.setCycleCount(1);
            back.play();
        }

        progressLabel.setText("");
        enableButtons(false);
        nextButton.setDisable(true);
    }

    // ============ Helpers ============
    private void resetButtonStyles() {
        option1.setStyle("");  // ✅ instead of null
        option2.setStyle("");
        option3.setStyle("");
        option4.setStyle("");
    }

    private void enableButtons(boolean enable) {
        option1.setDisable(!enable);
        option2.setDisable(!enable);
        option3.setDisable(!enable);
        option4.setDisable(!enable);
    }

    private void updateLevelButtons() {
        level1Btn.setDisable(unlockedLevel < 1);
        level2Btn.setDisable(unlockedLevel < 2);
        level3Btn.setDisable(unlockedLevel < 3);
        level4Btn.setDisable(unlockedLevel < 4);
        level5Btn.setDisable(unlockedLevel < 5);
    }

    // ===================== Progress Persistence =====================

    /** Create progress table if it does not exist */
    private void ensureProgressTable() {
        final String sql =
                "CREATE TABLE IF NOT EXISTS progress (" +
                        "  category TEXT PRIMARY KEY," +
                        "  unlocked_level INTEGER NOT NULL" +
                        ")";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.execute();
        } catch (Exception e) {
            System.out.println("❌ ensureProgressTable: " + e.getMessage());
        }
    }

    /** Read unlocked level from DB for the category (1 if not found) */
    private int getUnlockedLevel(String category) {
        final String sql = "SELECT unlocked_level FROM progress WHERE category = ?";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int lvl = rs.getInt("unlocked_level");
                    return Math.max(1, Math.min(lvl, maxLevel));
                }
            }
        } catch (Exception e) {
            System.out.println("❌ getUnlockedLevel: " + e.getMessage());
        }
        return 1;
    }

    /** Save/Update unlocked level in DB (keep the max value) */
    private void saveUnlockedLevel(String category, int newUnlocked) {
        // SQLite UPSERT (3.24+). Keep the max between existing and new value
        final String sql =
                "INSERT INTO progress(category, unlocked_level) VALUES(?, ?) " +
                        "ON CONFLICT(category) DO UPDATE SET " +
                        "unlocked_level = CASE WHEN excluded.unlocked_level > progress.unlocked_level " +
                        "THEN excluded.unlocked_level ELSE progress.unlocked_level END";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category);
            ps.setInt(2, Math.max(1, Math.min(newUnlocked, maxLevel)));
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("❌ saveUnlockedLevel: " + e.getMessage());
        }
    }

    // ============ Inner Class Question ============
    private static class Question {
        String text;
        List<String> options;
        int correctOptionIndex;

        Question(String t, List<String> opts, int correctIndex) {
            text = t;
            options = new ArrayList<>(opts);
            correctOptionIndex = correctIndex - 1;
        }

        void shuffleOptions() {
            String ans = options.get(correctOptionIndex);
            Collections.shuffle(options);
            correctOptionIndex = options.indexOf(ans);
        }

        boolean isCorrect(int selectedIndex) {
            return (selectedIndex - 1) == correctOptionIndex;
        }
    }
}
