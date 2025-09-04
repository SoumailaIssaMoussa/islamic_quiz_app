package com.islamic_game.model;

import com.islamic_game.database.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Représente la progression d’un utilisateur dans un thème du jeu islamique.
 * Chaque utilisateur a un "niveau débloqué" par catégorie (coran, jeune, prière, prophète, croyance).
 * Cette classe gère aussi directement la persistance (SQLite) sans DAO séparé.
 */
public class UserProgress {
    private int userId;         // Identifiant unique de l’utilisateur
    private String category;    // Thème : coran, jeune, priere, prophete, croyance
    private int levelUnlocked;  // Dernier niveau débloqué (entre 1 et 5)

    // --- Constructeurs ---
    public UserProgress() {
    }

    public UserProgress(int userId, String category, int levelUnlocked) {
        this.userId = userId;
        this.category = category;
        this.levelUnlocked = levelUnlocked;
    }

    // --- Getters ---
    public int getUserId() { return userId; }
    public String getCategory() { return category; }
    public int getLevelUnlocked() { return levelUnlocked; }

    // --- Setters ---
    public void setUserId(int userId) { this.userId = userId; }
    public void setCategory(String category) { this.category = category; }
    public void setLevelUnlocked(int levelUnlocked) {
        if (levelUnlocked < 1) {
            this.levelUnlocked = 1;
        } else if (levelUnlocked > 5) {
            this.levelUnlocked = 5;
        } else {
            this.levelUnlocked = levelUnlocked;
        }
    }

    // --- Méthodes métier ---
    public boolean isLevelUnlocked(int level) {
        return level <= this.levelUnlocked;
    }

    public void unlockNextLevel() {
        if (this.levelUnlocked < 5) {
            this.levelUnlocked++;
            saveOrUpdate(); // ✅ update direct en BDD
        }
    }

    // --- Persistance en BDD ---

    /**
     * Sauvegarde ou met à jour la progression en base de données.
     */
    public void saveOrUpdate() {
        String sqlCheck = "SELECT * FROM user_progress WHERE user_id=? AND category=?";
        String sqlInsert = "INSERT INTO user_progress (user_id, category, level_unlocked) VALUES (?,?,?)";
        String sqlUpdate = "UPDATE user_progress SET level_unlocked=? WHERE user_id=? AND category=?";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement checkStmt = conn.prepareStatement(sqlCheck)) {

            checkStmt.setInt(1, this.userId);
            checkStmt.setString(2, this.category);

            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                // existe déjà → update
                try (PreparedStatement updateStmt = conn.prepareStatement(sqlUpdate)) {
                    updateStmt.setInt(1, this.levelUnlocked);
                    updateStmt.setInt(2, this.userId);
                    updateStmt.setString(3, this.category);
                    updateStmt.executeUpdate();
                }
            } else {
                // sinon → insert
                try (PreparedStatement insertStmt = conn.prepareStatement(sqlInsert)) {
                    insertStmt.setInt(1, this.userId);
                    insertStmt.setString(2, this.category);
                    insertStmt.setInt(3, this.levelUnlocked);
                    insertStmt.executeUpdate();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Récupère la progression d’un utilisateur pour une catégorie donnée.
     */
    public static UserProgress getProgress(int userId, String category) {
        String sql = "SELECT * FROM user_progress WHERE user_id=? AND category=?";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, category);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new UserProgress(
                        rs.getInt("user_id"),
                        rs.getString("category"),
                        rs.getInt("level_unlocked")
                );
            } else {
                // si pas encore dans la base → créer par défaut au niveau 1
                UserProgress progress = new UserProgress(userId, category, 1);
                progress.saveOrUpdate();
                return progress;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Récupère toutes les progressions d’un utilisateur (pour les 5 thèmes).
     */
    public static List<UserProgress> getAllProgress(int userId) {
        List<UserProgress> progresses = new ArrayList<>();
        String sql = "SELECT * FROM user_progress WHERE user_id=?";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                progresses.add(new UserProgress(
                        rs.getInt("user_id"),
                        rs.getString("category"),
                        rs.getInt("level_unlocked")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return progresses;
    }

    @Override
    public String toString() {
        return "UserProgress{" +
                "userId=" + userId +
                ", category='" + category + '\'' +
                ", levelUnlocked=" + levelUnlocked +
                '}';
    }
}
