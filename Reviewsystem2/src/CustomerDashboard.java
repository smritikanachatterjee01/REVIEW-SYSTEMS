import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class CustomerDashboard extends JFrame {
    private int customerId;
    private String customerName;
    private JTabbedPane tabbedPane;

    private final Color primaryColor = new Color(34, 139, 34);
    private final Color secondaryColor = new Color(144, 238, 144);
    private final Color accentColor = new Color(0, 100, 0);
    private final Color backgroundColor = new Color(240, 255, 240);

    public CustomerDashboard(int customerId, String customerName) {
        this.customerId = customerId;
        this.customerName = customerName;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Customer Dashboard - " + customerName);
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(backgroundColor);

        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(secondaryColor);
        tabbedPane.setForeground(accentColor);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabbedPane.addTab("Submit Feedback", new SubmitFeedback(customerId, this));
        tabbedPane.addTab("My Reviews", new MyReviews(customerId));

        add(tabbedPane);

        // Menu Bar
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(primaryColor);

        JMenu menu = new JMenu("Account");
        menu.setForeground(Color.WHITE);
        menu.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.setBackground(secondaryColor);
        logoutItem.setForeground(accentColor);
        logoutItem.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        logoutItem.addActionListener(e -> logout());

        menu.add(logoutItem);
        menuBar.add(menu);
        setJMenuBar(menuBar);
    }

    public void refreshReviews() {
        tabbedPane.setComponentAt(1, new MyReviews(customerId));
    }

    private void logout() {
        new LoginPage().setVisible(true);
        this.dispose();
    }
}