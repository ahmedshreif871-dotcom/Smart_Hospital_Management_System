package billing.gui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

final class UiStyle {
    static final Color NAVY = new Color(24, 42, 72);
    static final Color BLUE = new Color(48, 112, 210);
    static final Color BG = new Color(245, 247, 251);
    static final Color TEXT = new Color(38, 50, 68);
    static final Color MUTED = new Color(112, 125, 145);
    static final Color GREEN = new Color(28, 145, 105);
    static final Color ORANGE = new Color(218, 145, 45);
    static final Color RED = new Color(190, 72, 75);

    private UiStyle() { }

    static JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.PLAIN, 12));
        b.setForeground(Color.WHITE);
        b.setBackground(color);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 15, 10, 15));
        b.setOpaque(true);
        return b;
    }

    static JTextField field(int columns) {
        JTextField f = new JTextField(columns);
        f.setFont(new Font("Arial", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 235)),
                new EmptyBorder(8, 9, 8, 9)));
        return f;
    }
}
