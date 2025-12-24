package ui;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;

public class StudentLoginPage extends JFrame {
    private JTextField idField;
    private JPasswordField passwordField;

    public StudentLoginPage() {
        setTitle("Student Login");
        // Adjusted size for better default view
        setSize(400, 350); // Increased height a bit more
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8); // Slightly reduced insets for more compact look
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- BACK BUTTON ---
        JButton backButton = new JButton("< Back");
        backButton.setFont(new Font("Arial", Font.PLAIN, 12));
        gbc.gridx = 0;
        gbc.gridy = 0; // Top-left corner
        gbc.gridwidth = 2; // Allow it to span two columns
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        add(backButton, gbc);

        // --- Student ID Label and Field ---
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST; // Align labels to the left
        gbc.gridwidth = 1; // Reset gridwidth

        gbc.gridx = 0; gbc.gridy = 1; // Moved to row 1
        add(new JLabel("Student ID (12 digits):"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; // Moved to row 1
        idField = new JTextField(20);
        add(idField, gbc);

        // --- Password Label and Field ---
        gbc.gridx = 0; gbc.gridy = 2; // Moved to row 2
        add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; // Moved to row 2
        passwordField = new JPasswordField(20);
        add(passwordField, gbc);

        // --- Login and Register Buttons ---
        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setPreferredSize(new Dimension(100, 30));

        JButton registerButton = new JButton("Register");
        registerButton.setFont(new Font("Arial", Font.PLAIN, 12));
        registerButton.setPreferredSize(new Dimension(100, 30)); // Give register button a similar preferred size

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0)); // Use FlowLayout for buttons
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        gbc.gridx = 0;
        gbc.gridy = 3; // Moved to row 3
        gbc.gridwidth = 2; // Span two columns
        gbc.anchor = GridBagConstraints.CENTER; // Center the panel
        gbc.weighty = 1.0; // Give this row extra vertical space
        add(buttonPanel, gbc);


        // --- ACTION LISTENERS ---
        passwordField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleLogin();
                }
            }
        });
        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> new StudentRegistrationPage());
        backButton.addActionListener(e -> {
            dispose();
            new HomePage();
        });

        setVisible(true);
    }

    // --- handleLogin() method (no changes) ---
    private void handleLogin() {
        String id = idField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (!id.matches("\\d{12}")) {
            JOptionPane.showMessageDialog(this, "Student ID must be exactly 12 digits.", "Invalid ID", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Password cannot be empty.", "Invalid Password", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String authHeader = "Basic " + Base64.getEncoder().encodeToString(
                    (id + ":" + password).getBytes());
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/student/status"))
                    .header("Authorization", authHeader)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonObject app = JsonParser.parseString(response.body()).getAsJsonObject();
                dispose();
                new StudentStatusPage(app);

            } else if (response.statusCode() == 404) {
                JOptionPane.showMessageDialog(this, "Login successful! Please fill out your application.");
                dispose();
                new StudentFormPage(id, authHeader);

            } else if (response.statusCode() == 401) {
                JOptionPane.showMessageDialog(this, "Invalid Student ID or Password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Server error: " + response.statusCode(), "Login Failed", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not connect to the server.", "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}