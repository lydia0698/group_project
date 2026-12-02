package view.components;

import view.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;

/** Table renderer that pairs an ingredient name with its mapped local icon. */
public class IngredientCellRenderer extends DefaultTableCellRenderer {

    private static final Font APPLE_EMOJI_FONT =
            new Font("Apple Color Emoji", Font.PLAIN, 21);

    @Override
    public Component getTableCellRendererComponent(JTable table,
                                                   Object value,
                                                   boolean selected,
                                                   boolean focused,
                                                   int row,
                                                   int column) {
        JLabel baseLabel = (JLabel) super.getTableCellRendererComponent(
                table, value, selected, focused, row, column);
        String ingredientName = value == null ? "" : value.toString();

        Color background = selected
                ? table.getSelectionBackground()
                : table.getBackground();
        Color foreground = selected
                ? table.getSelectionForeground()
                : table.getForeground();

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setBackground(background);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));

        JLabel emojiLabel = new JLabel(IngredientEmojiMapper.emojiFor(ingredientName));
        emojiLabel.setFont(APPLE_EMOJI_FONT);
        emojiLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        emojiLabel.setForeground(foreground);

        JLabel nameLabel = new JLabel(baseLabel.getText());
        nameLabel.setFont(UITheme.BODY_FONT.deriveFont(Font.BOLD));
        nameLabel.setForeground(foreground);

        panel.add(emojiLabel);
        panel.add(nameLabel);
        return panel;
    }
}
