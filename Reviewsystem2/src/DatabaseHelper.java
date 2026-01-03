import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper {
    public static List<AllFeedback.Feedback> getAllFeedback(Connection conn) throws SQLException {
        List<AllFeedback.Feedback> feedbackList = new ArrayList<>();
        String query = "SELECT f.feedback_id, c.name, f.rating, f.comments, " +
                "f.submission_date, f.status FROM feedback f " +
                "JOIN customers c ON f.customer_id = c.customer_id " +
                "ORDER BY f.submission_date DESC";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                feedbackList.add(new AllFeedback.Feedback(
                        rs.getInt("feedback_id"),
                        rs.getString("name"),
                        rs.getInt("rating"),
                        rs.getString("comments"),
                        rs.getTimestamp("submission_date"),
                        rs.getString("status")
                ));
            }
        }
        return feedbackList;
    }

    public static boolean updateFeedbackStatus(Connection conn, int feedbackId, String status) throws SQLException {
        String query = "UPDATE feedback SET status = ? WHERE feedback_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, status);
            stmt.setInt(2, feedbackId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
}