package view.components;

import interface_adapter.generate_shopping_list.ShoppingListRow;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Optional;

public final class ShoppingQuantityDialog {

    private ShoppingQuantityDialog() {
    }

    public static Optional<String> show(
            Component parent,
            ShoppingListRow item) {

        JTextField amountField = new JTextField(12);

        JComboBox<String> unitBox = new JComboBox<>(
                new String[]{
                        "pcs", "clove", "g", "kg",
                        "ml", "l", "cup", "tsp", "tbsp"
                });

        JPanel information =
                new JPanel(new GridLayout(0, 1, 0, 6));

        information.add(new JLabel(
                "Ingredient: " + item.getIngredient()));

        information.add(new JLabel(
                "Current requirement: " + item.getRequired()));

        information.add(new JLabel(
                "In pantry: " + item.getAvailable()));

        information.add(new JLabel(
                "Enter the TOTAL required amount for this ingredient."));

        information.add(new JLabel(
                "Use a unit compatible with your pantry quantity."));

        information.add(new JLabel(
                "Recalculating will reset the Purchased checkboxes."));

        JPanel inputs =
                new JPanel(new GridLayout(2, 2, 12, 10));

        inputs.add(new JLabel("Required quantity"));
        inputs.add(amountField);
        inputs.add(new JLabel("Unit"));
        inputs.add(unitBox);

        JPanel form = new JPanel(new BorderLayout(0, 16));
        form.add(information, BorderLayout.NORTH);
        form.add(inputs, BorderLayout.CENTER);

        while (true) {
            int choice = JOptionPane.showConfirmDialog(
                    parent,
                    form,
                    "Confirm Quantity",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (choice != JOptionPane.OK_OPTION) {
                return Optional.empty();
            }

            BigDecimal amount;

            try {
                amount = new BigDecimal(
                        amountField.getText().trim());

                if (amount.signum() <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException exception) {
                JOptionPane.showMessageDialog(
                        parent,
                        "Enter a positive number, such as 5 or 0.5.",
                        "Check quantity",
                        JOptionPane.WARNING_MESSAGE);

                continue;
            }

            return Optional.of(
                    amount.stripTrailingZeros().toPlainString()
                            + " " + unitBox.getSelectedItem());
        }
    }
}
