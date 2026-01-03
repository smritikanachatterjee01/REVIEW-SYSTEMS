import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.text.DecimalFormat;

public class Statistics extends JPanel {
    private final Color greenColor = new Color(34, 139, 34);
    private final Color lightGreen = new Color(144, 238, 144);
    private final Color darkGreen = new Color(0, 100, 0);
    private final Color backgroundColor = new Color(240, 255, 240);

    private JPanel summaryPanel;
    private JPanel distributionsPanel;

    public Statistics() {
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(lightGreen);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Title panel with refresh button
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(lightGreen);

        JLabel titleLabel = new JLabel("Feedback Statistics", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(darkGreen);
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        // Refresh button
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBackground(greenColor);
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshButton.addActionListener(e -> refreshStatistics());
        titlePanel.add(refreshButton, BorderLayout.EAST);

        add(titlePanel, BorderLayout.NORTH);

        // Main content panel
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        mainPanel.setBackground(lightGreen);

        summaryPanel = createStatsSubPanel("Summary Statistics");
        distributionsPanel = createStatsSubPanel("Distributions");

        loadStatistics();

        mainPanel.add(summaryPanel);
        mainPanel.add(distributionsPanel);
        add(mainPanel, BorderLayout.CENTER);
    }

    private void loadStatistics() {
        summaryPanel.removeAll();
        distributionsPanel.removeAll();

        try (Connection conn = DBConnection.getConnection()) {
            addStatCard(summaryPanel, "📊 Average Rating", getAverageRating(conn));
            addStatCard(summaryPanel, "📝 Total Feedback", getTotalFeedback(conn));
            addRatingDistribution(distributionsPanel, conn);
            addStatusDistribution(distributionsPanel, conn);
        } catch (SQLException ex) {
            JLabel errorLabel = new JLabel("Error loading statistics", SwingConstants.CENTER);
            errorLabel.setForeground(Color.RED);
            summaryPanel.add(errorLabel);
            ex.printStackTrace();
        }

        summaryPanel.revalidate();
        summaryPanel.repaint();
        distributionsPanel.revalidate();
        distributionsPanel.repaint();
    }

    public void refreshStatistics() {
        loadStatistics();
    }

    private JPanel createStatsSubPanel(String title) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(backgroundColor);
        return panel;
    }

    private void addStatCard(JPanel panel, String title, String value) {
        JPanel card = new JPanel(new BorderLayout(10, 5));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(greenColor, 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(darkGreen);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(greenColor);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        panel.add(card);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
    }

    private void addRatingDistribution(JPanel panel, Connection conn) throws SQLException {
        JPanel ratingPanel = new JPanel(new BorderLayout());
        ratingPanel.setBorder(BorderFactory.createTitledBorder("Rating Distribution"));
        ratingPanel.setBackground(backgroundColor);

        JPanel barsPanel = new JPanel(new GridLayout(5, 1, 5, 5));
        barsPanel.setBackground(backgroundColor);

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT rating, COUNT(*) FROM feedback GROUP BY rating ORDER BY rating")) {
            while (rs.next()) {
                int rating = rs.getInt(1);
                int count = rs.getInt(2);
                addRatingBar(barsPanel, rating, count);
            }
        }

        ratingPanel.add(barsPanel, BorderLayout.CENTER);
        panel.add(ratingPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
    }

    private void addRatingBar(JPanel panel, int rating, int count) {
        JPanel barPanel = new JPanel(new BorderLayout());
        barPanel.setBackground(backgroundColor);

        JLabel label = new JLabel(rating + " Stars: " + count);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        barPanel.add(label, BorderLayout.WEST);

        JProgressBar bar = new JProgressBar(0, getMaxCountForRatingBars());
        bar.setValue(count);
        bar.setStringPainted(true);
        bar.setForeground(getRatingColor(rating));
        bar.setBackground(Color.WHITE);
        barPanel.add(bar, BorderLayout.CENTER);

        panel.add(barPanel);
    }

    private void addStatusDistribution(JPanel panel, Connection conn) throws SQLException {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createTitledBorder("Status Distribution"));
        statusPanel.setBackground(backgroundColor);

        JPanel barsPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        barsPanel.setBackground(backgroundColor);

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT status, COUNT(*) FROM feedback GROUP BY status")) {
            while (rs.next()) {
                String status = rs.getString(1);
                int count = rs.getInt(2);
                addStatusBar(barsPanel, status, count);
            }
        }

        statusPanel.add(barsPanel, BorderLayout.CENTER);
        panel.add(statusPanel);
    }

    private void addStatusBar(JPanel panel, String status, int count) {
        JPanel barPanel = new JPanel(new BorderLayout());
        barPanel.setBackground(backgroundColor);

        JLabel label = new JLabel(status + ": " + count);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        barPanel.add(label, BorderLayout.WEST);

        JProgressBar bar = new JProgressBar(0, getMaxCountForStatusBars());
        bar.setValue(count);
        bar.setStringPainted(true);
        bar.setForeground(getStatusColor(status));
        bar.setBackground(Color.WHITE);
        barPanel.add(bar, BorderLayout.CENTER);

        panel.add(barPanel);
    }

    private String getAverageRating(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT AVG(rating) FROM feedback")) {
            DecimalFormat df = new DecimalFormat("#.##");
            return rs.next() ? df.format(rs.getDouble(1)) : "N/A";
        }
    }

    private String getTotalFeedback(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM feedback")) {
            return rs.next() ? String.valueOf(rs.getInt(1)) : "0";
        }
    }

    private int getMaxCountForRatingBars() { return 100; }
    private int getMaxCountForStatusBars() { return 100; }

    private Color getRatingColor(int rating) {
        switch (rating) {
            case 1: return new Color(255, 99, 71);  // Tomato
            case 2: return new Color(255, 165, 0);   // Orange
            case 3: return new Color(255, 215, 0);   // Gold
            case 4: return new Color(154, 205, 50);  // Yellow Green
            case 5: return greenColor;               // Forest Green
            default: return Color.GRAY;
        }
    }

    private Color getStatusColor(String status) {
        switch (status.toLowerCase()) {
            case "pending": return new Color(255, 165, 0);   // Orange
            case "approved": return greenColor;              // Forest Green
            case "rejected": return new Color(220, 53, 69); // Red
            default: return Color.GRAY;
        }
    }
}