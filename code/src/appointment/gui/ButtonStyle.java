package appointment.gui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.JButton;

/** Colors/fonts for the Appointments and Queue buttons, matching the Patients and Doctors screens. */
final class ButtonStyle {
    static final Color PRIMARY = new Color(0, 0, 153);    // main action (like "+ Add Patient")
    static final Color SUCCESS = new Color(0, 153, 51);   // positive action (like "Call next")
    static final Color INFO    = new Color(0, 153, 153);  // neutral action (like "View details")
    static final Color WARNING = new Color(204, 102, 0);  // caution (like "Show All")
    static final Color DANGER  = new Color(255, 0, 51);   // destructive (like "Deactivate")

    private ButtonStyle() {}

    static void apply(JButton button, Color background, int fontSize) {
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI Black", Font.BOLD, fontSize));
        button.setFocusPainted(false);
        button.setOpaque(true);
    }
}