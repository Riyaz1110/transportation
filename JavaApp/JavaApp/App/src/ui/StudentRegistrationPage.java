package ui;

import com.google.gson.Gson;
import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

public class StudentRegistrationPage extends JFrame {
    private JTextField idField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    public StudentRegistrationPage() {
        setTitle("Student Registration");
        setSize(450, 300);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE); // Don't exit app
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addLabelAndField("Student ID (12 digits):", idField = new JTextField(20), gbc, 0);
        addLabelAndField("Password:", passwordField = new JPasswordField(20), gbc, 1);
        addLabelAndField("Confirm Password:", confirmPasswordField = new JPasswordField(20), gbc, 2);

        JButton registerButton = new JButton("Register");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(registerButton, gbc);

        registerButton.addActionListener(e -> handleRegister());

        setVisible(true);
    }

    private void addLabelAndField(String label, JTextField field, GridBagConstraints gbc, int y) {
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST;
        add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.gridy = y;
        add(field, gbc);
    }

    private void handleRegister() {
        String id = idField.getText().trim();
        String pass = new String(passwordField.getPassword());
        String confirmPass = new String(confirmPasswordField.getPassword());

        if (!id.matches("\\d{12}")) {
            JOptionPane.showMessageDialog(this, "Student ID must be 12 digits.", "Invalid ID", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pass.isEmpty() || pass.length() <8) {
            JOptionPane.showMessageDialog(this, "Password must be at least 8 characters.", "Invalid Password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Map<String, String> requestBody = Map.of("studentId", id, "password", pass);
            String jsonBody = new Gson().toJson(requestBody);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/auth/register"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 201) {
                JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.");
                dispose(); // Close registration window
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed: " + response.body(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not connect to the server.", "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}