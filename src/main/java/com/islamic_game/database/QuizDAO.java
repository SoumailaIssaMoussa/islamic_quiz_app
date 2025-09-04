package com.islamic_game.database;

import com.islamic_game.model.Question;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuizDAO {

    public static List<Question> getQuestionsByCategoryAndLevel(String category, int level) {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM questions WHERE category=? AND level=?";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, category);
            stmt.setInt(2, level);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String[] options = {rs.getString("option1"), rs.getString("option2"),
                        rs.getString("option3"), rs.getString("option4")};
                Question q = new Question(rs.getInt("id"),
                        rs.getString("category"),
                        rs.getInt("level"),
                        rs.getString("question_text"),
                        options,
                        rs.getInt("correct_option"));
                questions.add(q);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return questions;
    }
}
