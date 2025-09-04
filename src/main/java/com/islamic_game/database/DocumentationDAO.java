package com.islamic_game.database;



import com.islamic_game.model.Documentation;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DocumentationDAO {

    public static List<Documentation> getDocsByCategory(String category) {
        List<Documentation> docs = new ArrayList<>();
        String sql = "SELECT * FROM documentation WHERE category=?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, category);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Documentation doc = new Documentation(
                        rs.getInt("id"),
                        rs.getString("category"),
                        rs.getString("title"),
                        rs.getString("content")
                );
                docs.add(doc);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return docs;
    }
}

