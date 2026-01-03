import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AllFeedback extends JPanel {
    private AdminDashboard parent;
    private final Color greenColor = new Color(34, 139, 34);
    private final Color lightGreen = new Color(144, 238, 144);
    private final Color darkGreen = new Color(0, 100, 0);
    private JTable feedbackTable;
    private FeedbackTableModel tableModel;

    public AllFeedback(AdminDashboard parent) {
        this.parent = parent;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(lightGreen);

        // Title panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(lightGreen);

        JLabel titleLabel = new JLabel("All Feedback", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(darkGreen);
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        // Refresh button
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBackground(greenColor);
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshButton.addActionListener(e -> refreshFeedbackData());
        titlePanel.add(refreshButton, BorderLayout.EAST);

        add(titlePanel, BorderLayout.NORTH);

        // Create table with data
        List<Feedback> feedbackList = getAllFeedback();
        tableModel = new FeedbackTableModel(feedbackList);
        feedbackTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(230, 255, 230));
                }
                return c;
            }
        };

        feedbackTable.setFillsViewportHeight(true);
        feedbackTable.setRowHeight(30);
        feedbackTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        feedbackTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        feedbackTable.getTableHeader().setBackground(greenColor);
        feedbackTable.getTableHeader().setForeground(Color.WHITE);

        // Center-align all columns except comments
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < feedbackTable.getColumnCount(); i++) {
            if (i != 3) { // Skip comments column from centering
                feedbackTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        // Status column with combo box editor
        TableColumn statusColumn = feedbackTable.getColumnModel().getColumn(5);
        statusColumn.setCellRenderer(new StatusRenderer());
        statusColumn.setCellEditor(new StatusEditor(this));

        JScrollPane scrollPane = new JScrollPane(feedbackTable);
        scrollPane.getViewport().setBackground(lightGreen);
        add(scrollPane, BorderLayout.CENTER);
    }

    private List<Feedback> getAllFeedback() {
        try (Connection conn = DBConnection.getConnection()) {
            return DatabaseHelper.getAllFeedback(conn);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error loading feedback", "Error", JOptionPane.ERROR_MESSAGE);
            return new ArrayList<>();
        }
    }

    public void refreshFeedbackData() {
        List<Feedback> updatedFeedback = getAllFeedback();
        tableModel.setFeedbackList(updatedFeedback);
        tableModel.fireTableDataChanged();

        // Restore the status column editor
        TableColumn statusColumn = feedbackTable.getColumnModel().getColumn(5);
        statusColumn.setCellRenderer(new StatusRenderer());
        statusColumn.setCellEditor(new StatusEditor(this));
    }

    // Status Renderer with color coding
    private class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            String status = value.toString();
            if (status.equals("Approved")) {
                c.setBackground(new Color(144, 238, 144)); // Light green
                c.setForeground(Color.BLACK);
            } else if (status.equals("Rejected")) {
                c.setBackground(new Color(255, 182, 193)); // Light red
                c.setForeground(Color.BLACK);
            } else {
                c.setBackground(new Color(255, 255, 153)); // Light yellow
                c.setForeground(Color.BLACK);
            }

            if (isSelected) {
                c.setBackground(table.getSelectionBackground());
                c.setForeground(table.getSelectionForeground());
            }

            setHorizontalAlignment(JLabel.CENTER);
            return c;
        }
    }

    // Status Editor with combo box
    private class StatusEditor extends DefaultCellEditor {
        private final AllFeedback parent;
        private String originalStatus;
        private int feedbackId;

        public StatusEditor(AllFeedback parent) {
            super(new JComboBox<>(new String[]{"Pending", "Approved", "Rejected"}));
            this.parent = parent;
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            JComboBox<String> comboBox = (JComboBox<String>) super.getTableCellEditorComponent(
                    table, value, isSelected, row, column);

            // Get the feedback ID from the first column
            feedbackId = (int) table.getModel().getValueAt(row, 0);
            originalStatus = value.toString();
            comboBox.setSelectedItem(originalStatus);

            return comboBox;
        }

        @Override
        public Object getCellEditorValue() {
            String newStatus = (String) super.getCellEditorValue();

            if (!newStatus.equals(originalStatus)) {
                try (Connection conn = DBConnection.getConnection()) {
                    if (DatabaseHelper.updateFeedbackStatus(conn, feedbackId, newStatus)) {
                        parent.refreshFeedbackData();
                        JOptionPane.showMessageDialog(parent,
                                "Status updated successfully!", "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(parent,
                                "Failed to update status", "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(parent,
                            "Database error: " + ex.getMessage(), "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }

            return newStatus;
        }
    }

    // Table model for feedback
    private class FeedbackTableModel extends AbstractTableModel {
        private List<Feedback> feedbackList;
        private final String[] columnNames = {
                "Feedback ID", "Customer", "Rating", "Comments", "Date", "Status"
        };

        public FeedbackTableModel(List<Feedback> feedbackList) {
            this.feedbackList = feedbackList;
        }

        public void setFeedbackList(List<Feedback> feedbackList) {
            this.feedbackList = feedbackList;
        }

        @Override public int getRowCount() { return feedbackList.size(); }
        @Override public int getColumnCount() { return columnNames.length; }
        @Override public String getColumnName(int column) { return columnNames[column]; }

        @Override
        public Object getValueAt(int row, int column) {
            Feedback feedback = feedbackList.get(row);
            switch (column) {
                case 0: return feedback.getId();
                case 1: return feedback.getCustomerName();
                case 2: return feedback.getRating();
                case 3: return feedback.getComments();
                case 4: return feedback.getSubmissionDate();
                case 5: return feedback.getStatus();
                default: return null;
            }
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            switch (columnIndex) {
                case 0: return Integer.class;
                case 2: return Integer.class;
                case 4: return Timestamp.class;
                default: return String.class;
            }
        }
    }

    public static class Feedback {
        private final int id;
        private final String customerName;
        private final int rating;
        private final String comments;
        private final Timestamp submissionDate;
        private final String status;

        public Feedback(int id, String customerName, int rating, String comments,
                        Timestamp submissionDate, String status) {
            this.id = id;
            this.customerName = customerName;
            this.rating = rating;
            this.comments = comments;
            this.submissionDate = submissionDate;
            this.status = status;
        }

        public int getId() { return id; }
        public String getCustomerName() { return customerName; }
        public int getRating() { return rating; }
        public String getComments() { return comments; }
        public Timestamp getSubmissionDate() { return submissionDate; }
        public String getStatus() { return status; }
    }
}