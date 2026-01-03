import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerManagementPanel extends JPanel {
    private final Color primaryColor = new Color(34, 139, 34);
    private final Color secondaryColor = new Color(144, 238, 144);
    private final Color accentColor = new Color(0, 100, 0);
    private final Color backgroundColor = new Color(240, 255, 240);

    public CustomerManagementPanel() {
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(backgroundColor);

        JLabel titleLabel = new JLabel("Customer Management", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(accentColor);
        add(titleLabel, BorderLayout.NORTH);

        List<Customer> customers = getAllCustomers();
        CustomerTableModel model = new CustomerTableModel(customers);
        JTable table = new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(230, 255, 230));
                }
                return c;
            }
        };

        table.setFillsViewportHeight(true);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(primaryColor);
        table.getTableHeader().setForeground(Color.WHITE);

        // Center-align all columns except name and email
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i != 1 && i != 2) { // Skip name and email columns from centering
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(backgroundColor);
        add(scrollPane, BorderLayout.CENTER);

        // Add refresh button
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBackground(primaryColor);
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshButton.addActionListener(e -> refreshData());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(backgroundColor);
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT customer_id, name, email, registration_date FROM customers ORDER BY customer_id";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Customer customer = new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getTimestamp("registration_date")
                );
                customers.add(customer);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error loading customers: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }

        return customers;
    }

    private void refreshData() {
        List<Customer> customers = getAllCustomers();
        CustomerTableModel model = new CustomerTableModel(customers);
        JTable table = (JTable) ((JScrollPane) getComponent(1)).getViewport().getView();
        table.setModel(model);
    }

    private static class CustomerTableModel extends AbstractTableModel {
        private final List<Customer> customers;
        private final String[] columnNames = {
                "ID", "Name", "Email", "Registration Date"
        };

        public CustomerTableModel(List<Customer> customers) {
            this.customers = customers;
        }

        @Override
        public int getRowCount() {
            return customers.size();
        }

        @Override
        public int getColumnCount() {
            return columnNames.length;
        }

        @Override
        public String getColumnName(int column) {
            return columnNames[column];
        }

        @Override
        public Object getValueAt(int row, int column) {
            Customer customer = customers.get(row);
            switch (column) {
                case 0: return customer.getId();
                case 1: return customer.getName();
                case 2: return customer.getEmail();
                case 3: return customer.getRegistrationDate();
                default: return null;
            }
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            switch (columnIndex) {
                case 0: return Integer.class;
                case 3: return Timestamp.class;
                default: return String.class;
            }
        }
    }

    private static class Customer {
        private final int id;
        private final String name;
        private final String email;
        private final Timestamp registrationDate;

        public Customer(int id, String name, String email, Timestamp registrationDate) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.registrationDate = registrationDate;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public Timestamp getRegistrationDate() { return registrationDate; }
    }
}