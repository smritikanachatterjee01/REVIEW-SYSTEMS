import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginPage extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private JTextField usernameField; // Added for admin login

    public LoginPage() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Login System");
        setSize(800, 600); // Increased height to accommodate admin fields
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Color bgColor = new Color(240, 255, 240);
        Color buttonColor = new Color(34, 139, 34);
        Color textColor = new Color(0, 100, 0);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(bgColor);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title Label
        JLabel titleLabel = new JLabel("Feedback System Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(textColor);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // Customer Login Section
        JLabel customerLabel = new JLabel("Customer Login", SwingConstants.CENTER);
        customerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        customerLabel.setForeground(textColor);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        mainPanel.add(customerLabel, gbc);

        // Email Field
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Arial", Font.BOLD, 14));
        emailLabel.setForeground(textColor);
        mainPanel.add(emailLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        emailField = new JTextField(20);
        emailField.setPreferredSize(new Dimension(220, 35));
        emailField.setFont(new Font("Arial", Font.PLAIN, 16));
        mainPanel.add(emailField, gbc);

        // Password Field
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.BOLD, 14));
        passLabel.setForeground(textColor);
        mainPanel.add(passLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        passwordField = new JPasswordField(20);
        passwordField.setPreferredSize(new Dimension(220, 35));
        passwordField.setFont(new Font("Arial", Font.PLAIN, 16));
        mainPanel.add(passwordField, gbc);

        // Customer Login Button
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton customerLoginBtn = createStyledButton("Customer Login", buttonColor, Color.WHITE, e -> loginCustomer());
        mainPanel.add(customerLoginBtn, gbc);

        // Sign Up Button
        gbc.gridx = 0; gbc.gridy = 5;
        JButton signupBtn = createStyledButton("Sign Up", buttonColor, Color.WHITE, e -> signupCustomer());
        mainPanel.add(signupBtn, gbc);

        // Separator
        JSeparator separator = new JSeparator();
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(separator, gbc);

        // Admin Login Section
        JLabel adminLabel = new JLabel("Admin Login", SwingConstants.CENTER);
        adminLabel.setFont(new Font("Arial", Font.BOLD, 16));
        adminLabel.setForeground(textColor);
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        mainPanel.add(adminLabel, gbc);

        // Username Field
        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 1;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));
        userLabel.setForeground(textColor);
        mainPanel.add(userLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 8;
        usernameField = new JTextField(20);
        usernameField.setPreferredSize(new Dimension(220, 35));
        usernameField.setFont(new Font("Arial", Font.PLAIN, 16));
        mainPanel.add(usernameField, gbc);

        // Admin Password Field
        gbc.gridx = 0; gbc.gridy = 9;
        JLabel adminPassLabel = new JLabel("Password:");
        adminPassLabel.setFont(new Font("Arial", Font.BOLD, 14));
        adminPassLabel.setForeground(textColor);
        mainPanel.add(adminPassLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 9;
        JPasswordField adminPasswordField = new JPasswordField(20);
        adminPasswordField.setPreferredSize(new Dimension(220, 35));
        adminPasswordField.setFont(new Font("Arial", Font.PLAIN, 16));
        mainPanel.add(adminPasswordField, gbc);

        // Admin Login Button
        gbc.gridx = 0; gbc.gridy = 10; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton adminLoginBtn = createStyledButton("Admin Login", buttonColor, Color.WHITE,
                e -> loginAdmin(usernameField.getText().trim(), new String(adminPasswordField.getPassword()).trim()));
        mainPanel.add(adminLoginBtn, gbc);

        add(mainPanel);
    }

    private JButton createStyledButton(String text, Color bgColor, Color fgColor, ActionListener action) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(180, 40));
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        button.addActionListener(action);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void loginCustomer() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both email and password", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT customer_id, name FROM customers WHERE email = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, email);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int customerId = rs.getInt("customer_id");
                String name = rs.getString("name");
                new CustomerDashboard(customerId, name).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid email or password", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database connection error", "System Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void loginAdmin(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT admin_id FROM admin WHERE username = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                new AdminDashboard().setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database connection error", "System Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void signupCustomer() {
        JPanel signupPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        signupPanel.setBackground(new Color(240, 255, 240));

        JTextField nameField = new JTextField(12);
        JTextField emailField = new JTextField(12);
        JPasswordField passwordField = new JPasswordField(12);

        signupPanel.add(new JLabel("Name:"));
        signupPanel.add(nameField);
        signupPanel.add(new JLabel("Email:"));
        signupPanel.add(emailField);
        signupPanel.add(new JLabel("Password:"));
        signupPanel.add(passwordField);

        int result = JOptionPane.showConfirmDialog(
                this,
                signupPanel,
                "Customer Registration",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try (Connection conn = DBConnection.getConnection()) {
                String query = "INSERT INTO customers (name, email, password) VALUES (?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, name);
                stmt.setString(2, email);
                stmt.setString(3, password);

                if (stmt.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this,
                            "Registration successful!\nPlease login with your new credentials.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException ex) {
                String errorMsg = ex.getMessage().contains("Duplicate entry")
                        ? "Email already registered"
                        : "Registration failed";
                JOptionPane.showMessageDialog(this, errorMsg, "Registration Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}