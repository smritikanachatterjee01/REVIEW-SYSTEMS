import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MyReviews extends JPanel {
    private int customerId;
    private final Color primaryColor = new Color(34, 139, 34);
    private final Color secondaryColor = new Color(144, 238, 144);
    private final Color accentColor = new Color(0, 100, 0);
    private final Color backgroundColor = new Color(240, 255, 240);

    public MyReviews(int customerId) {
        this.customerId = customerId;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(backgroundColor);

        JLabel titleLabel = new JLabel("My Feedback History");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(accentColor);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel, BorderLayout.NORTH);

        List<Feedback> feedbackList = getCustomerFeedback();

        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        model.setColumnIdentifiers(new String[]{"ID", "Rating", "Comments", "Date", "Status"});

        for (Feedback feedback : feedbackList) {
            model.addRow(new Object[]{
                    feedback.getId(),
                    feedback.getRating(),
                    feedback.getComments(),
                    feedback.getSubmissionDate(),
                    feedback.getStatus()
            });
        }

        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(primaryColor);
        table.getTableHeader().setForeground(Color.WHITE);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i != 2) {
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (column == 4) {
                    String status = value.toString();
                    if ("Approved".equals(status)) {
                        c.setBackground(new Color(144, 238, 144));
                    } else if ("Rejected".equals(status)) {
                        c.setBackground(new Color(255, 182, 193));
                    } else {
                        c.setBackground(new Color(255, 255, 153));
                    }
                } else {
                    c.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                }

                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(backgroundColor);
        add(scrollPane, BorderLayout.CENTER);
    }

    private List<Feedback> getCustomerFeedback() {
        List<Feedback> feedbackList = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT feedback_id, rating, comments, submission_date, status " +
                    "FROM feedback WHERE customer_id = ? ORDER BY submission_date DESC";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, customerId);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Feedback feedback = new Feedback(
                        rs.getInt("feedback_id"),
                        rs.getInt("rating"),
                        rs.getString("comments"),
                        rs.getTimestamp("submission_date"),
                        rs.getString("status")
                );
                feedbackList.add(feedback);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error loading feedback history",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }

        return feedbackList;
    }

    private static class Feedback {
        private int id;
        private int rating;
        private String comments;
        private Timestamp submissionDate;
        private String status;

        public Feedback(int id, int rating, String comments, Timestamp submissionDate, String status) {
            this.id = id;
            this.rating = rating;
            this.comments = comments;
            this.submissionDate = submissionDate;
            this.status = status;
        }

        public int getId() { return id; }
        public int getRating() { return rating; }
        public String getComments() { return comments; }
        public Timestamp getSubmissionDate() { return submissionDate; }
        public String getStatus() { return status; }
    }
}