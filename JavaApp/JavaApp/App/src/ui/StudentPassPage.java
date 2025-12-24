package ui;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

/**
 * This JFrame holds and displays the custom-drawn pass panel.
 * (This class is unchanged)
 */
public class StudentPassPage extends JFrame {

    public StudentPassPage(String studentName, String from, String to, String duration, String type) {
        setTitle("Your Transport Pass");
        PassPanel passPanel = new PassPanel(studentName, from, to, duration, type);

        add(passPanel);

        setSize(500, 320); // Made it slightly wider
        setDefaultCloseOperation(DISPOSE_ON_CLOSE); // Changed from EXIT
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }
}

/**
 * A custom JPanel that draws a much more professional-looking pass.
 */
class PassPanel extends JPanel {

    private String studentName, from, to, duration, type;
    private BufferedImage logo;

    // Fonts
    private final Font FONT_TITLE = new Font("Arial", Font.BOLD, 20);
    private final Font FONT_STATUS = new Font("Arial", Font.BOLD, 22);
    private final Font FONT_LABEL = new Font("Arial", Font.PLAIN, 12);
    private final Font FONT_VALUE = new Font("Arial", Font.BOLD, 16);
    private final Font FONT_WATERMARK = new Font("Arial", Font.BOLD, 50);

    // Colors
    private final Color COLOR_BG = new Color(240, 245, 255); // Light blue
    private final Color COLOR_BORDER = new Color(150, 180, 220); // Deeper blue
    private final Color COLOR_GREEN = new Color(0, 140, 0);
    private final Color COLOR_WATERMARK = new Color(0, 0, 0, 15); // Black with 15 alpha
    private final Color COLOR_TEXT_LABEL = new Color(100, 100, 100); // Gray

    public PassPanel(String studentName, String from, String to, String duration, String type) {
        this.studentName = studentName;
        this.from = from;
        this.to = to;
        this.duration = duration;
        this.type = type;

        setBackground(Color.WHITE); // Background of the JFrame

        // Load the logo from src/main/resources
        try {
            URL logoUrl = getClass().getResource("/logo.png");
            if (logoUrl != null) {
                logo = ImageIO.read(logoUrl);
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Could not load logo.png");
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create(); // Create a copy to not mess up other rendering
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int x = 20;
        int y = 20;
        int w = getWidth() - (x * 2);
        int h = getHeight() - (y * 2);
        int arc = 25; // Arc radius for rounded corners

        // --- 1. Draw Background & Border ---
        g2.setColor(COLOR_BG);
        g2.fill(new RoundRectangle2D.Double(x, y, w, h, arc, arc));
        g2.setColor(COLOR_BORDER);
        g2.setStroke(new BasicStroke(2));
        g2.draw(new RoundRectangle2D.Double(x, y, w, h, arc, arc));

        g2.setStroke(new BasicStroke(1)); // Reset stroke

        // --- 2. Draw Watermark (e.g., "PASS") ---
        g2.setFont(FONT_WATERMARK);
        g2.setColor(COLOR_WATERMARK);
        // Save old transform
        java.awt.geom.AffineTransform oldTransform = g2.getTransform();
        // Rotate
        g2.rotate(Math.toRadians(-20), getWidth() / 2.0, getHeight() / 2.0 + 20);
        g2.drawString("PASS M-TICKET", getWidth() / 2 - 150, getHeight() / 2 + 30);
        // Restore old transform
        g2.setTransform(oldTransform);

        // --- 3. Draw Logo ---
        if (logo != null) {
            g2.drawImage(logo, x + 20, y + 15, 60, 60, null);
        }

        // --- 4. Draw Title & Status ---
        g2.setFont(FONT_TITLE);
        g2.setColor(Color.BLACK);
        g2.drawString(type.toUpperCase() + " PASS", x + 90, y + 45);

        g2.setFont(FONT_STATUS);
        g2.setColor(COLOR_GREEN);
        g2.drawString("APPROVED", w - 110, y + 45);

        // --- 5. Draw Dividing Line ---
        g2.setColor(COLOR_BORDER);
        g2.drawLine(x + 20, y + 80, w + x - 20, y + 80);

        // --- 6. Draw Details ---
        int contentX = x + 30;
        int contentY = y + 120;
        int lineSpacing = 40;
        int labelOffset = 130;

        // Student Name
        drawLabelAndValue(g2, "Student Name", studentName, contentX, contentY);

        // Duration
        drawLabelAndValue(g2, "Duration", duration, contentX + (w/2), contentY);

        contentY += lineSpacing;

        // From
        drawLabelAndValue(g2, "From", from, contentX, contentY);

        // To
        drawLabelAndValue(g2, "To", to, contentX + (w/2), contentY);

        contentY += lineSpacing;

        // Valid From (Date)
        drawLabelAndValue(g2, "Date Issued", java.time.LocalDate.now().toString(), contentX, contentY);


        g2.dispose(); // Clean up
    }

    /**
     * Helper method to draw a label and its value
     */
    private void drawLabelAndValue(Graphics2D g2, String label, String value, int x, int y) {
        g2.setFont(FONT_LABEL);
        g2.setColor(COLOR_TEXT_LABEL);
        g2.drawString(label, x, y);

        g2.setFont(FONT_VALUE);
        g2.setColor(Color.BLACK);
        g2.drawString(value, x, y + 20); // Value drawn below the label
    }
}