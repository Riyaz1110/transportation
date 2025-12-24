package ui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class AdminDashboard extends JFrame {
    private JTable table;
    private JLabel countLabel;
    private DefaultTableModel model;
    private String authHeader; // To store the login token

    // Constructor now accepts the authHeader from the login page
    public AdminDashboard(String authHeader) {
        this.authHeader = authHeader; // Store the auth token

        setTitle("Admin Dashboard");
        setSize(800, 400);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // 1. Initialize components first
        countLabel = new JLabel("Loading applicants...");
        JButton approveBtn = new JButton("Approve");
        JButton rejectBtn = new JButton("Reject");

        // 2. Set up the table model
        String[] columns = {"ID", "Name", "Dept", "From", "To", "Type", "Status"};
        model = new DefaultTableModel(columns, 0); // Start with 0 rows
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        // 3. Set up the UI layout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(countLabel, BorderLayout.WEST);

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(approveBtn);
        bottomPanel.add(rejectBtn);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // 4. Add action listeners
        approveBtn.addActionListener(e -> updateStatus("Approved"));
        rejectBtn.addActionListener(e -> updateStatus("Rejected"));

        // 5. Load data from the server
        loadApplicantData();

        // 6. Show the window
        setVisible(true);
    }

    /**
     * Fetches application data from the backend and populates the table.
     */
    private void loadApplicantData() {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/admin/applications"))
                    .header("Authorization", this.authHeader) // Add auth token
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonArray apps = JsonParser.parseString(response.body()).getAsJsonArray();
                model.setRowCount(0); // Clear existing data

                for (JsonElement appElement : apps) {
                    JsonObject app = appElement.getAsJsonObject();
                    model.addRow(new Object[]{
                            app.get("id").getAsString(),
                            app.get("studentName").getAsString(),
                            app.get("department").getAsString(),
                            app.get("fromStation").getAsString(),
                            app.get("toStation").getAsString(),
                            app.get("transportType").getAsString(),
                            app.get("status").getAsString()
                    });
                }
                countLabel.setText("Total Pending Applicants: " + model.getRowCount());
            } else {
                JOptionPane.showMessageDialog(this, "Failed to load data. Status: " + response.statusCode(), "Error", JOptionPane.ERROR_MESSAGE);
                dispose(); // Close dashboard if we can't load data
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not connect to the server.", "Connection Error", JOptionPane.ERROR_MESSAGE);
            dispose(); // Close dashboard
        }
    }

    /**
     * Sends an update (Approve/Reject) to the backend for the selected applicant.
     */
    private void updateStatus(String newStatus) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an applicant first!");
            return;
        }

        // Get the ID from the first column (index 0)
        String id = (String) model.getValueAt(row, 0);
        String endpointSuffix = newStatus.equals("Approved") ? "approve" : "reject";
        String endpoint = "http://localhost:8080/api/admin/applications/" + id + "/" + endpointSuffix;

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .header("Authorization", this.authHeader) // Add auth token
                    .PUT(HttpRequest.BodyPublishers.noBody()) // PUT request
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                // Update the status in the table UI
                model.setValueAt(newStatus, row, 6); // 6 is the "Status" column
                JOptionPane.showMessageDialog(this, "Application " + newStatus + "!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update status. Server responded: " + response.statusCode(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not connect to the server.", "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}