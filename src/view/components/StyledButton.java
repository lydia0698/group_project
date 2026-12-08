package view.components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import view.theme.UITheme;

/** Button with the shared application sizing and color variants. */
public class StyledButton extends JButton {

  /** Defines the visual styles for a themed button. */
  public enum Variant {
    PRIMARY,
    SECONDARY,
    DANGER
  }

  /** Creates a text button using the default variant. */
  public StyledButton(String text) {
    this(text, null, Variant.PRIMARY);
  }

  /** Creates a text button with the given variant. */
  public StyledButton(String text, Variant variant) {
    this(text, null, variant);
  }

  /** Creates a button with the given text, icon, and variant. */
  public StyledButton(String text, Icon icon, Variant variant) {
    super(text, icon);
    setFont(UITheme.BUTTON_FONT);
    setIconTextGap(8);
    setFocusPainted(false);
    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    setPreferredSize(
        new Dimension(Math.max(110, getPreferredSize().width + 24), UITheme.INPUT_HEIGHT));
    setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
    putClientProperty("JButton.buttonType", "roundRect");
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
