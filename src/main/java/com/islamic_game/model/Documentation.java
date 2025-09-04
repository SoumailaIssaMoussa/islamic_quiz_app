package com.islamic_game.model;



public class Documentation {
    private int id;
    private String category;
    private String title;
    private String content;

    // Constructeur par défaut
    public Documentation() {
    }

    // Constructeur avec paramètres
    public Documentation(int id, String category, String title, String content) {
        this.id = id;
        this.category = category;
        this.title = title;
        this.content = content;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    // Méthode toString (utile pour debug ou affichage dans une ListView)
    @Override
    public String toString() {
        return "Documentation{" +
                "id=" + id +
                ", category='" + category + '\'' +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                '}';
    }
}
