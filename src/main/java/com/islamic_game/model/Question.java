package com.islamic_game.model;



import java.util.Arrays;

public class Question {
    private int id;
    private String category;
    private int level;
    private String questionText;
    private String[] options;
    private int correctOption; // index (0-3) de la bonne réponse

    // Constructeur par défaut (nécessaire pour certaines utilisations)
    public Question() {
    }

    // Constructeur avec paramètres
    public Question(int id, String category, int level, String questionText, String[] options, int correctOption) {
        this.id = id;
        this.category = category;
        this.level = level;
        this.questionText = questionText;
        this.options = options;
        this.correctOption = correctOption;
    }

    // Getters
    public int getId() { return id; }
    public String getCategory() { return category; }
    public int getLevel() { return level; }
    public String getQuestionText() { return questionText; }
    public String[] getOptions() { return options; }
    public int getCorrectOption() { return correctOption; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setCategory(String category) { this.category = category; }
    public void setLevel(int level) { this.level = level; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public void setOptions(String[] options) { this.options = options; }
    public void setCorrectOption(int correctOption) { this.correctOption = correctOption; }

    // toString pour debug ou affichage rapide
    @Override
    public String toString() {
        return "Question{" +
                "id=" + id +
                ", category='" + category + '\'' +
                ", level=" + level +
                ", questionText='" + questionText + '\'' +
                ", options=" + Arrays.toString(options) +
                ", correctOption=" + correctOption +
                '}';
    }
}
