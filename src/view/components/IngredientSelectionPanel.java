package view.components;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.ScrollPaneConstants;
import view.theme.UITheme;

/** Displays ingredients as selectable chips. */
public class IngredientSelectionPanel extends JPanel {

  private final Set<String> selectedIngredients = new LinkedHashSet<>();

  private List<String> availableIngredients = List.of();

  private final JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));

  private final Consumer<Integer> onSelectionChanged;

  /** Creates a panel that reports changes to the number of selected ingredients. */
  public IngredientSelectionPanel(Consumer<Integer> onSelectionChanged) {

    this.onSelectionChanged = onSelectionChanged;

    setLayout(new BorderLayout());
    setOpaque(false);

    chips.setOpaque(false);

    JScrollPane scroll = new JScrollPane(chips);

    scroll.setBorder(BorderFactory.createEmptyBorder());
    scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
    scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);

    scroll.getViewport().setBackground(UITheme.CARD_BG);
    scroll.setPreferredSize(new Dimension(400, 60));

    add(scroll, BorderLayout.CENTER);
  }

  /** Replaces the available ingredients and preserves selections still in the list. */
  public void setIngredients(List<String> ingredients) {

    availableIngredients = List.copyOf(new LinkedHashSet<>(ingredients));

    selectedIngredients.retainAll(availableIngredients);

    renderChips();
  }

  public List<String> getSelectedIngredients() {
    return List.copyOf(selectedIngredients);
  }

  /** Clears all selected ingredients and refreshes the chips. */
  public void clearSelection() {
    selectedIngredients.clear();
    renderChips();
  }

  private void renderChips() {

    chips.removeAll();

    for (String ingredient : availableIngredients) {

      JToggleButton chip =
          new JToggleButton(IngredientEmojiMapper.emojiFor(ingredient) + "  " + ingredient);

      chip.setFont(UITheme.BODY_FONT);
      chip.setForeground(UITheme.TEXT_PRIMARY);
      chip.setFocusPainted(false);

      chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

      chip.putClientProperty("JButton.buttonType", "roundRect");

      chip.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

      chip.setSelected(selectedIngredients.contains(ingredient));

      updateChipColor(chip);

      chip.addActionListener(
          e -> {
            if (chip.isSelected()) {
              selectedIngredients.add(ingredient);
            } else {
              selectedIngredients.remove(ingredient);
            }

            updateChipColor(chip);

            onSelectionChanged.accept(selectedIngredients.size());
          });

      chips.add(chip);
    }

    if (availableIngredients.isEmpty()) {
      JLabel empty = new JLabel("Add ingredients to My Pantry first.");

      empty.setForeground(UITheme.TEXT_SECONDARY);
      chips.add(empty);
    }

    onSelectionChanged.accept(selectedIngredients.size());

    chips.revalidate();
    chips.repaint();
  }

  private void updateChipColor(JToggleButton chip) {
    chip.setBackground(chip.isSelected() ? UITheme.SELECTED_BG : UITheme.PAGE_BG);
  }
}
