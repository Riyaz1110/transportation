package ui;

import com.google.gson.Gson;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class StudentFormPage extends JFrame {
    private JTextField nameField, deptField, batchField, aadharField, addressField, dateField;
    private JComboBox<String> transportTypeBox, durationBox, toStationDropdown;
    private JTextField otherToStationField, fromStationFieldBus, toStationFieldBus;
    private JPanel stationPanel;
    private String studentId;
    private String authHeader; // Field to store the auth token

    // Constructor now accepts studentId and authHeader
    public StudentFormPage(String studentId, String authHeader) {
        this.studentId = studentId;
        this.authHeader = authHeader; // Store the auth token

        setTitle("Student Application Form");
        setSize(600, 650);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // ... (rest of the constructor UI setup is identical) ...
        String[] durations = {"Monthly", "Quarterly", "Annual"};
        int y = 0;
        nameField = new JTextField(20);
        deptField = new JTextField(20);
        batchField = new JTextField(20);
        aadharField = new JTextField(20);
        addressField = new JTextField(20);
        dateField = new JTextField(20);
        dateField.setText(LocalDate.now().toString());
        nameField.addActionListener(e -> deptField.requestFocus());
        deptField.addActionListener(e -> batchField.requestFocus());
        batchField.addActionListener(e -> aadharField.requestFocus());
        aadharField.addActionListener(e -> addressField.requestFocus());
        addressField.addActionListener(e -> dateField.requestFocus());
        dateField.addActionListener(e -> transportTypeBox.requestFocus());
        addLabelAndField("Student Name:", nameField, gbc, y++);
        addLabelAndField("Department:", deptField, gbc, y++);
        addLabelAndField("Batch:", batchField, gbc, y++);
        addLabelAndField("Aadhar Number:", aadharField, gbc, y++);
        addLabelAndField("Address:", addressField, gbc, y++);
        addLabelAndField("Date (YYYY-MM-DD):", dateField, gbc, y++);
        gbc.gridx = 0; gbc.gridy = y;
        add(new JLabel("Transport Type:"), gbc);
        transportTypeBox = new JComboBox<>(new String[]{"Train", "Bus"});
        gbc.gridx = 1;
        add(transportTypeBox, gbc);
        y++;
        stationPanel = new JPanel(new GridBagLayout());
        gbc.gridx = 0; gbc.gridy = y;
        gbc.gridwidth = 2;
        add(stationPanel, gbc);
        y++;
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = y;
        add(new JLabel("Duration:"), gbc);
        durationBox = new JComboBox<>(durations);
        gbc.gridx = 1;
        add(durationBox, gbc);
        y++;
        JButton submitBtn = new JButton("Submit Application");
        gbc.gridx = 0; gbc.gridy = y;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(submitBtn, gbc);
        transportTypeBox.addActionListener(e -> updateStationFields());
        submitBtn.addActionListener(e -> handleSubmit());
        updateStationFields();
        setVisible(true);
    }

    private void addLabelAndField(String label, JTextField field, GridBagConstraints gbc, int y) {
        gbc.gridx = 0; gbc.gridy = y;
        add(new JLabel(label), gbc);
        gbc.gridx = 1;
        add(field, gbc);
    }

    private void updateStationFields() {
        // ... (this method is identical, no changes) ...
        stationPanel.removeAll();
        String selected = (String) transportTypeBox.getSelectedItem();
        GridBagConstraints spGbc = new GridBagConstraints();
        spGbc.insets = new Insets(5, 5, 5, 5);
        spGbc.anchor = GridBagConstraints.WEST;
        if ("Train".equals(selected)) {
            JLabel fromLabel = new JLabel("From Station:");
            JLabel fromFixed = new JLabel("kavaraipettai");
            JLabel toLabel = new JLabel("To Station:");
            toStationDropdown = new JComboBox<>(new String[]{

                    // Chennai Central / Beach core stations
                    "Chennai Central",
                    "Chennai Beach",
                    "Chennai Fort",
                    "Chennai Park",
                    "Chennai Park Town",
                    "Chennai Egmore",

                    // Chennai Central → Arakkonam Line
                    "Perambur",
                    "Perambur Carriage Works",
                    "Perambur Loco Works",
                    "Villivakkam",
                    "Korattur",
                    "Padi",
                    "Anna Nagar West",
                    "Ambattur",
                    "Avadi",
                    "Pattabiram",
                    "Nemilicherry",
                    "Veppampattu",
                    "Sevvapet Road",
                    "Putlur",
                    "Tiruvallur",
                    "Kavanur",
                    "Takattur",
                    "Egattur Halt",
                    "Kadambattur",
                    "Senji Panambakkam",
                    "Manavur",
                    "Tiruvalangadu",
                    "Mosur",
                    "Puliyamangalam",
                    "Arakkonam",

                    // Chennai Central → Sullurupeta Line
                    "Basin Bridge",
                    "Washermanpet",
                    "Royapuram",
                    "Vyasarpadi Jeeva",
                    "Korukkupet",
                    "Tondiarpet",
                    "Kathivakkam",
                    "Ennore",
                    "Attipattu",
                    "Attipattu Pudu Nagar",
                    "Minjur",
                    "Anuppambattu",
                    "Ponneri",
                    "Kavaraippettai",
                    "Gummidipoondi",
                    "Elavur",
                    "Arambakkam",
                    "Sullurupeta",

                    // South Line (Beach → Tambaram → Chengalpattu)
                    "St. Thomas Mount",
                    "Guindy",
                    "Saidapet",
                    "Mambalam",
                    "Kodambakkam",
                    "Nungambakkam",
                    "Chetpet",
                    "Pallavaram",
                    "Chrompet",
                    "Tambaram Sanatorium",
                    "Tambaram",
                    "Perungalathur",
                    "Vandalur",
                    "Urapakkam",
                    "Guduvancheri",
                    "Potheri",
                    "Kattangulathur",
                    "Maraimalai Nagar",
                    "Singaperumal Koil",
                    "Paranur",
                    "Chengalpattu",

                    // MRTS Line
                    "Chintadripet",
                    "Chepauk",
                    "Thiruvallikeni",
                    "Light House",
                    "Mundagakanniamman Koil",
                    "Thirumayilai",
                    "Mandaveli",
                    "Greenways Road",
                    "Kotturpuram",
                    "Kasturba Nagar",
                    "Indira Nagar",
                    "Thiruvanmiyur",
                    "Perungudi",
                    "Velachery",

                    // Generic
                    "Other"
            });

            otherToStationField = new JTextField(15);
            otherToStationField.setEnabled(false);
            otherToStationField.setVisible(false);
            toStationDropdown.addActionListener(e -> {
                String selectedTo = (String) toStationDropdown.getSelectedItem();
                boolean showOther = "Other".equals(selectedTo);
                otherToStationField.setEnabled(showOther);
                otherToStationField.setVisible(showOther);
                stationPanel.revalidate();
                stationPanel.repaint();
            });
            toStationDropdown.getEditor().getEditorComponent().addKeyListener(new KeyAdapter() {
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        if (otherToStationField.isVisible() && otherToStationField.isEnabled()) {
                            otherToStationField.requestFocus();
                        } else {
                            durationBox.requestFocus();
                        }
                    }
                }
            });
            if (otherToStationField != null) {
                otherToStationField.addActionListener(e -> durationBox.requestFocus());
            }
            spGbc.gridx = 0; spGbc.gridy = 0;
            stationPanel.add(fromLabel, spGbc);
            spGbc.gridx = 1;
            stationPanel.add(fromFixed, spGbc);
            spGbc.gridx = 0; spGbc.gridy = 1;
            stationPanel.add(toLabel, spGbc);
            spGbc.gridx = 1;
            stationPanel.add(toStationDropdown, spGbc);
            spGbc.gridx = 0; spGbc.gridy = 2;
            stationPanel.add(new JLabel("Other To Station:"), spGbc);
            spGbc.gridx = 1;
            stationPanel.add(otherToStationField, spGbc);
        } else {
            fromStationFieldBus = new JTextField(15);
            toStationFieldBus = new JTextField(15);
            fromStationFieldBus.addActionListener(e -> toStationFieldBus.requestFocus());
            toStationFieldBus.addActionListener(e -> durationBox.requestFocus());
            spGbc.gridx = 0; spGbc.gridy = 0;
            stationPanel.add(new JLabel("From Station:"), spGbc);
            spGbc.gridx = 1;
            stationPanel.add(fromStationFieldBus, spGbc);
            spGbc.gridx = 0; spGbc.gridy = 1;
            stationPanel.add(new JLabel("To Station:"), spGbc);
            spGbc.gridx = 1;
            stationPanel.add(toStationFieldBus, spGbc);
        }
        stationPanel.revalidate();
        stationPanel.repaint();
    }

    private void handleSubmit() {
        // --- Validation (Unchanged) ---
        if (nameField.getText().isEmpty() /* ... other checks ... */) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // ... all other validation ...
        String transport = (String) transportTypeBox.getSelectedItem();
        String fromStation = "";
        String toStation = "";
        if ("Train".equals(transport)) {
            fromStation = "Guindy";
            String selectedTo = (String) toStationDropdown.getSelectedItem();
            if ("Other".equals(selectedTo)) {
                toStation = otherToStationField.getText().trim();
                if (toStation.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter a custom station name.", "Missing To Station", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } else {
                toStation = selectedTo;
            }
        } else {
            fromStation = fromStationFieldBus.getText().trim();
            toStation = toStationFieldBus.getText().trim();
            if (fromStation.isEmpty() || toStation.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both From and To Stations.", "Missing Station Info", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        // --- HTTP Request (Updated) ---
        try {
            // 1. Collect data into a Map
            Map<String, String> applicationData = new HashMap<>();
            // We NO LONGER send studentId here
            applicationData.put("studentName", nameField.getText());
            applicationData.put("department", deptField.getText());
            applicationData.put("batch", batchField.getText());
            applicationData.put("aadharNumber", aadharField.getText());
            applicationData.put("address", addressField.getText());
            applicationData.put("applicationDate", dateField.getText());
            applicationData.put("transportType", transport);
            applicationData.put("duration", (String) durationBox.getSelectedItem());
            applicationData.put("fromStation", fromStation);
            applicationData.put("toStation", toStation);

            // 2. Convert to JSON
            Gson gson = new Gson();
            String jsonBody = gson.toJson(applicationData);

            // 3. Create and Send Request
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/student/apply"))
                    .header("Authorization", this.authHeader) // Add the auth token
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            // 4. Handle Response
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200 || response.statusCode() == 201) {
                JOptionPane.showMessageDialog(this, "Application submitted successfully!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Submission failed! Server responded with: " + response.body(), "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not connect to the server.", "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Main method for testing this frame individually
    public static void main(String[] args) {
        // Create a dummy auth token for testing
        String dummyAuth = "Basic " + Base64.getEncoder().encodeToString(("1234567890:studentpass").getBytes());
        SwingUtilities.invokeLater(() -> new StudentFormPage("1234567890", dummyAuth));
    }
}