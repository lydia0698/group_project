package view.components;

import view.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Color;

/** Compact pill label for storage conditions and status values. */
public class StatusBadge extends JLabel {

    public enum Tone {
        SUCCESS,
        WARNING,
        ERROR,
        NEUTRAL,
        INFO
    }

    public StatusBadge(String text, Tone tone) {
        super(text, SwingConstants.CENTER);
        setFont(UITheme.SMALL_FONT.deriveFont(java.awt.Font.BOLD));
        setOpaque(true);
        setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        putClientProperty("FlatLaf.style", "arc: 999");
        applyTone(tone);
    }

    public void setTone(Tone tone) {
        applyTone(tone);
        repaint();
    }

    private void applyTone(Tone tone) {
        Tone resolved = tone == null ? Tone.NEUTRAL : tone;

        switch (resolved) {
            case SUCCESS -> setColors(
                    new Color(0xE1EFE5), UITheme.SUCCESS);

            case WARNING -> setColors(
                    new Color(0xFFF0D5), UITheme.WARNING);

            case ERROR -> setColors(
                    new Color(0xFBE3E3), UITheme.ERROR);

            case NEUTRAL -> setColors(
                    UITheme.SIDEBAR_BG, UITheme.TEXT_SECONDARY);

            case INFO -> setColors(
                    new Color(0xE1EEFC), new Color(0x3267A8));

            default -> throw new IllegalStateException(
                    "Unknown badge tone: " + resolved);
        }
    }

    private void setColors(Color background, Color foreground) {
        setBackground(background);
        setForeground(foreground);
    }
}