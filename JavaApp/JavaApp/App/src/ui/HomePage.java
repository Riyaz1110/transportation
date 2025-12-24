package ui;

import com.formdev.flatlaf.FlatLightLaf; // <-- 1. IMPORT THIS
import javax.swing.*;
import java.awt.*;

public class HomePage extends JFrame {
    public HomePage() {
        setTitle("Transport Pass Portal");
        setSize(450, 320);
        setDefaultCloseOperation(EXIT_ON_CLOSE); // <-- 4. This is the only window that should EXIT
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- Add Padding ---
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Header panel with label
        JPanel headerPanel = new JPanel();
        JLabel heading = new JLabel("Choose Login Type", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        headerPanel.add(heading);

        // Center panel with buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(2, 1, 25, 25));

        JButton studentBtn = new JButton("Student Login");
        JButton adminBtn = new JButton("Admin Login");
        JButton regBtn = new JButton(" Student Register");

        Font buttonFont = new Font("Arial", Font.BOLD, 18);
        studentBtn.setFont(buttonFont);
        adminBtn.setFont(buttonFont);
        regBtn.setFont(buttonFont);

        studentBtn.setPreferredSize(new Dimension(220, 50));
        adminBtn.setPreferredSize(new Dimension(220, 50));
        regBtn.setPreferredSize(new Dimension(220, 50));

        buttonPanel.add(wrapInPanel(studentBtn));
        buttonPanel.add(wrapInPanel(adminBtn));
        buttonPanel.add(wrapInPanel(regBtn));

        add(headerPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);

        studentBtn.addActionListener(e -> {
            dispose();
            new StudentLoginPage();
        });

        adminBtn.addActionListener(e -> {
            dispose();
            new AdminLoginPage();
        });

        regBtn.addActionListener(e -> {
            dispose();
            new StudentRegistrationPage();
        });

        setVisible(true);
    }

    private JPanel wrapInPanel(JButton btn) {
        JPanel panel = new JPanel();
        panel.add(btn);
        return panel;
    }

    public static void main(String[] args) {
        // --- 2. ADD THIS LINE ---
        FlatLightLaf.setup(); // This sets the modern look and feel
        // Or try FlatDarkLaf.setup(); for a dark theme!

        // --- 3. Run the app ---
        SwingUtilities.invokeLater(HomePage::new);
    }
}