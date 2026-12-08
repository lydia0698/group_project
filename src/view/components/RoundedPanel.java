package view.components;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import view.theme.UITheme;

/** Panel that paints a solid rounded card background. */
public class RoundedPanel extends JPanel {

  private final int radius;
  private Color cardBackground;

  /** Creates a rounded panel with the default theme settings. */
  public RoundedPanel() {
    this(UITheme.CARD_RADIUS, UITheme.CARD_BG);
  }

  /** Creates a rounded panel with the given corner radius and background color. */
  public RoundedPanel(int radius, Color cardBackground) {
    if (radius < 0 || cardBackground == null) {
      throw new IllegalArgumentException("Radius and background are required");
    }
    this.radius = radius;
    this.cardBackground = cardBackground;
    setOpaque(false);
  }

  /** Updates the color used to paint the rounded background. */
  public void setCardBackground(Color cardBackground) {
    if (cardBackground == null) {
      throw new IllegalArgumentException("Card background is required");
    }
    this.cardBackground = cardBackground;
    repaint();
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    Graphics2D g2 = (Graphics2D) graphics.create();
    try {
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g2.setColor(cardBackground);
      g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
    } finally {
      g2.dispose();
    }
    super.paintComponent(graphics);
  }
}
