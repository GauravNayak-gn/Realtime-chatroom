package com.chatapp.dao;

import com.chatapp.model.Message;
import com.chatapp.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MessageDao {
    public boolean saveMessage(Message message) throws SQLException {
        String sql = "INSERT INTO messages (username, message_text) VALUES (?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, message.getUsername());
            pstmt.setString(2, message.getMessageText());
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    public List<Message> getRecentMessages(int limit) throws SQLException {
        List<Message> messages = new ArrayList<>();
        // Fetch last N messages and return them sorted chronologically (oldest first)
        String sql = "SELECT id, username, message_text, timestamp FROM (" +
                     "  SELECT id, username, message_text, timestamp FROM messages ORDER BY id DESC LIMIT ?" +
                     ") ORDER BY id ASC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Message msg = new Message(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("message_text"),
                        rs.getString("timestamp")
                    );
                    messages.add(msg);
                }
            }
        }
        return messages;
    }
}
