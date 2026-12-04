package view.components;

import interface_adapter.generate_shopping_list.ShoppingListRow;
import view.theme.UITheme;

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

        Window owner = parent == null
                ? null
                : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(
                owner,
                "Confirm quantity",
                Dialog.ModalityType.APPLICATION_MODAL);

        QuantityForm form = new QuantityForm(item);
        String[] result = {null};

        form.cancelButton.addActionListener(
                event -> dialog.dispose());

        form.confirmButton.addActionListener(event -> {
            if (form.unitBox.getSelectedItem() == null) {
                form.errorLabel.setText("Choose a unit.");
                form.unitBox.requestFocusInWindow();
                return;
            }

            try {
                BigDecimal amount = new BigDecimal(
                        form.amountField.getText().trim());

                if (amount.signum() <= 0) {
                    throw new NumberFormatException();
                }

                result[0] =
                        amount.stripTrailingZeros().toPlainString()
                                + " "
                                + form.unitBox.getSelectedItem();

                dialog.dispose();

            } catch (NumberFormatException exception) {
                form.errorLabel.setText(
                        "Enter a number greater than 0.");

                form.amountField.putClientProperty(
                        "JComponent.outline", "error");

                form.amountField.requestFocusInWindow();
                form.amountField.selectAll();
            }
        });

        dialog.setContentPane(form);
        dialog.setDefaultCloseOperation(
                WindowConstants.DISPOSE_ON_CLOSE);

        dialog.getRootPane().setDefaultButton(
                form.confirmButton);

        dialog.getRootPane().registerKeyboardAction(
                event -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);

        SwingUtilities.invokeLater(
                () -> form.amountField.requestFocusInWindow());

        dialog.setVisible(true);

        return Optional.ofNullable(result[0]);
    }

    private static class QuantityForm extends JPanel {

        private final JTextField amountField =
                new JTextField();

        private final JComboBox<String> unitBox =
                new JComboBox<>(new String[]{
                        "pcs", "clove", "g", "kg",
                        "ml", "l", "cup", "tsp", "tbsp"
                });

        private final JLabel errorLabel =
                new JLabel(" ");

        private final JButton cancelButton =
                new StyledButton(
                        "Cancel",
                        StyledButton.Variant.SECONDARY);

        private final JButton confirmButton =
                new StyledButton(
                        "Update list",
                        StyledButton.Variant.PRIMARY);

        private QuantityForm(ShoppingListRow item) {
            setLayout(new BorderLayout(0, 18));
            setBackground(UITheme.PAGE_BG);

            setBorder(BorderFactory.createEmptyBorder(
                    24, 24, 24, 24));

            JPanel heading = transparentPanel(
                    new BorderLayout(0, 6));

            JLabel title = new JLabel(item.getIngredient());
            title.setFont(UITheme.SECTION_FONT);
            title.setForeground(UITheme.TEXT_PRIMARY);
            title.setToolTipText(item.getIngredient());

            JLabel subtitle = new JLabel(
                    "Confirm the total amount needed.");

            subtitle.setFont(UITheme.SMALL_FONT);
            subtitle.setForeground(UITheme.TEXT_SECONDARY);

            heading.add(title, BorderLayout.NORTH);
            heading.add(subtitle, BorderLayout.CENTER);

            add(heading, BorderLayout.NORTH);

            RoundedPanel summary = new RoundedPanel();
            summary.setLayout(new GridLayout(2, 1, 0, 10));

            summary.setBorder(BorderFactory.createEmptyBorder(
                    14, 16, 14, 16));

            summary.add(detailRow(
                    "Recipe amount", item.getRequired()));

            summary.add(detailRow(
                    "Usable stock", item.getAvailable()));

            amountField.setFont(UITheme.BODY_FONT);

            amountField.putClientProperty(
                    "JTextField.placeholderText",
                    "e.g. 5 or 0.5");

            amountField.setPreferredSize(
                    new Dimension(230, UITheme.INPUT_HEIGHT));

            unitBox.setFont(UITheme.BODY_FONT);
            unitBox.setSelectedIndex(-1);

            unitBox.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(
                        JList<?> list,
                        Object value,
                        int index,
                        boolean selected,
                        boolean focused) {

                    super.getListCellRendererComponent(
                            list, value, index, selected, focused);

                    if (value == null) {
                        setText("Select unit");
                        setForeground(UITheme.TEXT_SECONDARY);
                    }

                    return this;
                }
            });

            unitBox.setPreferredSize(
                    new Dimension(125, UITheme.INPUT_HEIGHT));

            JPanel inputs = transparentPanel(
                    new BorderLayout(12, 0));

            inputs.add(
                    labeledField("Total needed", amountField),
                    BorderLayout.CENTER);

            inputs.add(
                    labeledField("Unit", unitBox),
                    BorderLayout.EAST);

            errorLabel.setFont(UITheme.SMALL_FONT);
            errorLabel.setForeground(UITheme.ERROR);

            JPanel entry = transparentPanel(
                    new BorderLayout(0, 6));

            entry.add(inputs, BorderLayout.CENTER);
            entry.add(errorLabel, BorderLayout.SOUTH);

            JPanel body = transparentPanel(
                    new BorderLayout(0, 16));

            body.add(summary, BorderLayout.NORTH);
            body.add(entry, BorderLayout.CENTER);

            add(body, BorderLayout.CENTER);

            JLabel note = new JLabel(
                    "Unchanged items keep their checkmarks.");

            note.setFont(UITheme.SMALL_FONT);
            note.setForeground(UITheme.TEXT_SECONDARY);

            JPanel buttons = transparentPanel(
                    new FlowLayout(FlowLayout.RIGHT, 0, 0));

            buttons.add(cancelButton);
            buttons.add(Box.createHorizontalStrut(10));
            buttons.add(confirmButton);

            JPanel footer = transparentPanel(
                    new BorderLayout(0, 12));

            footer.add(note, BorderLayout.NORTH);
            footer.add(buttons, BorderLayout.SOUTH);

            add(footer, BorderLayout.SOUTH);
        }
    }

    private static JPanel transparentPanel(
            LayoutManager layout) {

        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);

        return panel;
    }

    private static JPanel labeledField(
            String text,
            JComponent field) {

        JPanel panel = transparentPanel(
                new BorderLayout(0, 6));

        JLabel label = new JLabel(text);

        label.setFont(
                UITheme.SMALL_FONT.deriveFont(Font.BOLD));

        label.setForeground(UITheme.TEXT_PRIMARY);
        label.setLabelFor(field);

        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    private static JPanel detailRow(
            String text,
            String value) {

        JPanel panel = transparentPanel(
                new BorderLayout(16, 0));

        JLabel label = new JLabel(text);
        label.setFont(UITheme.SMALL_FONT);
        label.setForeground(UITheme.TEXT_SECONDARY);

        label.setPreferredSize(new Dimension(
                100, label.getPreferredSize().height));

        JLabel content = new JLabel(value);
        content.setFont(UITheme.BODY_FONT);
        content.setForeground(UITheme.TEXT_PRIMARY);
        content.setToolTipText(value);

        panel.add(label, BorderLayout.WEST);
        panel.add(content, BorderLayout.CENTER);

        return panel;
    }
}
