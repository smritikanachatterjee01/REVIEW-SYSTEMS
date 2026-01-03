import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class AdminDashboard extends JFrame {
    private JTabbedPane tabbedPane;
    private Color greenColor = new Color(34, 139, 34);
    private Color lightGreen = new Color(144, 238, 144);
    private Color darkGreen = new Color(0, 100, 0);
    private Color backgroundColor = new Color(240, 255, 240);

    public AdminDashboard() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Admin Dashboard");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(lightGreen);

        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(lightGreen);
        tabbedPane.setForeground(darkGreen);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabbedPane.addTab("All Feedback", new AllFeedback(this));
        tabbedPane.addTab("Statistics", new Statistics());
        tabbedPane.addTab("Customers", new CustomerManagementPanel());

        add(tabbedPane);

        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(greenColor);
        menuBar.setForeground(Color.WHITE);

        JMenu menu = new JMenu("Account");
        menu.setForeground(Color.WHITE);
        menu.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.setBackground(lightGreen);
        logoutItem.setForeground(darkGreen);
        logoutItem.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        logoutItem.addActionListener(e -> logout());

        menu.add(logoutItem);
        menuBar.add(menu);
        setJMenuBar(menuBar);
    }

    public void refreshFeedbackData() {
        tabbedPane.setComponentAt(0, new AllFeedback(this));
    }

    private void logout() {
        new LoginPage().setVisible(true);
        this.dispose();
    }
}