import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;

public class SubmitFeedback extends JPanel {
    private int customerId;
    private CustomerDashboard parent;

    private final Color primaryColor = new Color(34, 139, 34);
    private final Color accentColor = new Color(0, 100, 0);
    private final Color backgroundColor = new Color(240, 255, 240);

    public SubmitFeedback(int customerId, CustomerDashboard parent) {
        this.customerId = customerId;
        this.parent = parent;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        setBackground(backgroundColor);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(backgroundColor);

        // Title
        JLabel titleLabel = new JLabel("Submit Your Feedback");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(accentColor);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(titleLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Rating Section
        JPanel ratingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ratingPanel.setBackground(backgroundColor);
        JLabel ratingLabel = new JLabel("Rating (1-5):");
        ratingLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        ratingLabel.setForeground(accentColor);

        JComboBox<Integer> ratingCombo = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        ratingCombo.setBackground(Color.WHITE);
        ratingCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        ratingPanel.add(ratingLabel);
        ratingPanel.add(ratingCombo);
        formPanel.add(ratingPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Comments Section
        JPanel commentsPanel = new JPanel(new BorderLayout());
        commentsPanel.setBackground(backgroundColor);
        JLabel commentsLabel = new JLabel("Comments:");
        commentsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        commentsLabel.setForeground(accentColor);

        JTextArea commentsArea = new JTextArea(5, 30);
        commentsArea.setLineWrap(true);
        commentsArea.setWrapStyleWord(true);
        commentsArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane commentsScroll = new JScrollPane(commentsArea);
        commentsScroll.setBorder(BorderFactory.createLineBorder(primaryColor, 1));

        commentsPanel.add(commentsLabel, BorderLayout.NORTH);
        commentsPanel.add(commentsScroll, BorderLayout.CENTER);
        formPanel.add(commentsPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // Submit Button
        JButton submitButton = new JButton("Submit Feedback");
        submitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        submitButton.setBackground(primaryColor);
        submitButton.setForeground(Color.WHITE);
        submitButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submitButton.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        submitButton.addActionListener(e -> submitFeedback(ratingCombo, commentsArea));
        formPanel.add(submitButton);

        add(formPanel, BorderLayout.CENTER);
    }

    private void submitFeedback(JComboBox<Integer> ratingCombo, JTextArea commentsArea) {
        int rating = (int) ratingCombo.getSelectedItem();
        String comments = commentsArea.getText();

        if (comments.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your comments",
                    "Input Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String query = "INSERT INTO feedback (customer_id, rating, comments, status) VALUES (?, ?, ?, 'Pending')";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, customerId);
            stmt.setInt(2, rating);
            stmt.setString(3, comments);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this,
                        "Feedback submitted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                commentsArea.setText("");
                ratingCombo.setSelectedIndex(0);
                parent.refreshReviews();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error submitting feedback: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}