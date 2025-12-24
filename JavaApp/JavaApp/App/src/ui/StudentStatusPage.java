package ui;

import com.google.gson.JsonObject;
import javax.swing.*;
import java.awt.*;

public class StudentStatusPage extends JFrame {

    public StudentStatusPage(JsonObject app) {
        setTitle("Application Status");
        setSize(400, 250);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15)); // Gaps between components

        // Get status and data
        String status = app.get("status").getAsString();

        // --- Status Label ---
        JLabel statusLabel = new JLabel(status, SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 36));

        // Set color based on status
        if (status.equals("APPROVED")) {
            statusLabel.setForeground(new Color(0, 128, 0)); // Dark Green
        } else if (status.equals("REJECTED")) {
            statusLabel.setForeground(Color.RED);
        } else {
            statusLabel.setForeground(Color.BLUE); // Pending
        }

        // --- Message Label ---
        String message;
        if (status.equals("APPROVED")) {
            message = "Your pass is ready! Click below to view it.";
        } else if (status.equals("REJECTED")) {
            message = "We're sorry, your application was rejected.";
        } else {
            message = "Your application is still being processed.";
        }
        JLabel messageLabel = new JLabel(message, SwingConstants.CENTER);

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel();
        JButton viewPassButton = new JButton("View Pass");

        if (status.equals("APPROVED")) {
            // Only show the button if approved
            buttonPanel.add(viewPassButton);

            // Add action listener to open the pass page
            viewPassButton.addActionListener(e -> {
                new StudentPassPage(
                        app.get("studentName").getAsString(),
                        app.get("fromStation").getAsString(),
                        app.get("toStation").getAsString(),
                        app.get("duration").getAsString(),
                        app.get("transportType").getAsString()
                );
                dispose(); // Close this status window
            });
        }

        // Add components to frame
        add(statusLabel, BorderLayout.CENTER);
        add(messageLabel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);

        // Add padding
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        setVisible(true);
    }
}
