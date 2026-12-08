package view.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import view.theme.UITheme;

/** Top-level application branding header. */
public final class Header extends JPanel {

  /** Creates the application header. */
  public Header() {
    setLayout(new BorderLayout());
    setBackground(UITheme.HEADER_BG);
    setPreferredSize(new Dimension(0, UITheme.HEADER_HEIGHT));
    setBorder(BorderFactory.createEmptyBorder(0, UITheme.PAGE_PADDING, 0, UITheme.PAGE_PADDING));

    JLabel brand =
        new JLabel(
            "Smart Kitchen", new AppIcon(AppIcon.Type.CHEF_HAT, 32, Color.WHITE), JLabel.LEADING);
    brand.setIconTextGap(12);
    brand.setFont(UITheme.SECTION_FONT.deriveFont(22f));
    brand.setForeground(Color.WHITE);
    add(brand, BorderLayout.WEST);
  }
}
