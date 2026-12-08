package view.components;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import view.theme.UITheme;

/** Table renderer that pairs an ingredient name with its mapped local icon. */
public class IngredientCellRenderer extends DefaultTableCellRenderer {

  private static final Font APPLE_EMOJI_FONT = new Font("Apple Color Emoji", Font.PLAIN, 21);

  @Override
  public Component getTableCellRendererComponent(
      JTable table, Object value, boolean selected, boolean focused, int row, int column) {
    final JLabel baseLabel =
        (JLabel) super.getTableCellRendererComponent(table, value, selected, focused, row, column);
    String ingredientName = value == null ? "" : value.toString();

    Color background = selected ? table.getSelectionBackground() : table.getBackground();
    final Color foreground = selected ? table.getSelectionForeground() : table.getForeground();

    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
    panel.setBackground(background);
    panel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));

    JLabel emojiLabel = new JLabel(IngredientEmojiMapper.emojiFor(ingredientName));
    emojiLabel.setFont(APPLE_EMOJI_FONT);
    emojiLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
    emojiLabel.setForeground(foreground);

    JLabel nameLabel = new JLabel(baseLabel.getText());
    nameLabel.setFont(UITheme.BODY_FONT.deriveFont(Font.BOLD));
    nameLabel.setForeground(foreground);

    emojiLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
    nameLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

    panel.add(emojiLabel);
    panel.add(nameLabel);
    panel.add(Box.createHorizontalGlue());
    return panel;
  }
}
