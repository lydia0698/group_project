package view.components;

import view.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;

/** Button with the shared application sizing and color variants. */
public class StyledButton extends JButton {

    public enum Variant {
        PRIMARY,
        SECONDARY,
        DANGER
    }

    public StyledButton(String text) {
        this(text, null, Variant.PRIMARY);
    }

    public StyledButton(String text, Variant variant) {
        this(text, null, variant);
    }

    public StyledButton(String text, Icon icon, Variant variant) {
        super(text, icon);
        setFont(UITheme.BUTTON_FONT);
        setIconTextGap(8);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(
                Math.max(110, getPreferredSize().width + 24),
                UITheme.INPUT_HEIGHT));
        setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        putClientProperty("FlatLaf.style",
                "arc: " + UITheme.BUTTON_RADIUS + "; focusWidth: 0");
        applyVariant(variant);
    }

    private void applyVariant(Variant variant) {
        Variant resolved = variant == null ? Variant.PRIMARY : variant;
        switch (resolved) {
            case PRIMARY -> setColors(UITheme.PRIMARY, Color.WHITE);
            case SECONDARY -> setColors(UITheme.SELECTED_BG, UITheme.TEXT_PRIMARY);
            case DANGER -> setColors(UITheme.ERROR, Color.WHITE);
            default -> throw new IllegalStateException("Unknown button variant: " + resolved);
        }
    }

    private void setColors(Color background, Color foreground) {
        setBackground(background);
        setForeground(foreground);
    }
}
