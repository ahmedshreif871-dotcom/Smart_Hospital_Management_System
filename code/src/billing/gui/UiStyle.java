package billing.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

final class UiStyle {
    static final Color NAVY = new Color(0, 0, 153);          // نفس أزرق العناوين والزراير الأساسية
    static final Color TEAL = new Color(0, 115, 115);        // نفس زرار Search
    static final Color ORANGE = new Color(214, 115, 0);      // نفس زرار Show All
    static final Color BG = new Color(240, 242, 245);        // نفس خلفية باقي البانلز
    static final Color CARD_BG = Color.WHITE;
    static final Color TEXT = new Color(30, 41, 59);
    static final Color MUTED = new Color(100, 116, 139);
    static final Color GREEN = new Color(0, 153, 51);        // نفس لون online و Call next
    static final Color BLUE_ACTION = new Color(25, 95, 190);
    static final Color RED = new Color(220, 38, 38);

    private UiStyle() { }

    static JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(Color.WHITE);
        b.setBackground(color);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.setOpaque(true);
        return b;
    }

    static JTextField field(int columns) {
        JTextField f = new JTextField(columns);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(6, 10, 6, 10)));
        return f;
    }
}