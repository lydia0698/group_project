
package view;

import entity.PantryItem;
import entity.StorageCondition;
import interface_adapter.manage_pantry.ManagePantryController;
import interface_adapter.manage_pantry.ManagePantryViewModel;
import view.components.AppIcon;
import view.components.IngredientCellRenderer;
import view.components.PageHeader;
import view.components.RoundedPanel;
import view.components.StatusBadge;
import view.components.StyledButton;
import view.components.StyledTable;
import view.theme.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Date;

public class ManagePantryView extends JPanel {

    private final ManagePantryController controller;
    private final ManagePantryViewModel viewModel;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final CardLayout inventoryLayout = new CardLayout();
    private final JPanel inventoryContent = new JPanel(inventoryLayout);
    private final JLabel itemCountLabel = new JLabel();
    private final JTextField nameField = new JTextField();
    private final JTextField quantityField = new JTextField();
    private final JSpinner purchaseDateSpinner;
    private final JComboBox<StorageCondition> storageBox =
            new JComboBox<>(StorageCondition.values());
    private final JLabel formFeedback = new JLabel(" ");
    private boolean submittingAdd;
    private boolean firstInventoryLoad = true;

    public ManagePantryView(
            ManagePantryController controller,
            ManagePantryViewModel viewModel) {

        this.controller = controller;
        this.viewModel = viewModel;

        purchaseDateSpinner = createDateSpinner();

        setLayout(new BorderLayout(0, UITheme.COMPONENT_GAP));
        setBackground(UITheme.PAGE_BG);
        setBorder(BorderFactory.createEmptyBorder(
                UITheme.PAGE_PADDING,
                UITheme.PAGE_PADDING,
                UITheme.PAGE_PADDING,
                UITheme.PAGE_PADDING));

        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        PageHeader pageHeader = new PageHeader(
                "My Pantry",
                "Manage your ingredients and keep your kitchen organized.");
        pageHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        topSection.add(pageHeader);
        topSection.add(Box.createVerticalStrut(UITheme.COMPONENT_GAP));

        RoundedPanel addCard = createAddIngredientCard();
        addCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        topSection.add(addCard);
        add(topSection, BorderLayout.NORTH);

        String[] columns = {
                "ID",
                "Ingredient",
                "Quantity",
                "Purchase Date",
                "Storage Condition",
                "Actions"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Data stays read-only; the final model column hosts the
                // interactive Edit/Delete cell editor.
                return column == 5;
            }
        };

        table = new StyledTable(tableModel);

        // Keep ID in the table model, but hide it from the UI.
        table.removeColumn(table.getColumnModel().getColumn(0));
        configureInventoryTable();
        add(createInventoryCard(), BorderLayout.CENTER);

        viewModel.addPropertyChangeListener(evt -> {
            switch (evt.getPropertyName()) {
                case "items":
                    refreshTable();
                    break;
                case "message":
                    if (!viewModel.getMessage().isEmpty()) {
                        if (firstInventoryLoad
                                && "Current pantry inventory".equals(
                                viewModel.getMessage())) {
                            showFormFeedback(" ", false);
                        } else {
                            showFormFeedback(viewModel.getMessage(), false);
                        }
                        firstInventoryLoad = false;
                        if (submittingAdd) {
                            resetAddForm();
                            submittingAdd = false;
                        }
                    }
                    break;
                case "errorMessage":
                    if (!viewModel.getErrorMessage().isEmpty()) {
                        showFormFeedback(viewModel.getErrorMessage(), true);
                        submittingAdd = false;
                    }
                    break;
                default:
                    break;
            }
        });

        controller.listItems();
    }

    private RoundedPanel createAddIngredientCard() {
        RoundedPanel card = new RoundedPanel();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));

        JLabel sectionTitle = new JLabel("Add Ingredient");
        sectionTitle.setFont(UITheme.SECTION_FONT);
        sectionTitle.setForeground(UITheme.TEXT_PRIMARY);
        card.add(sectionTitle, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.NORTHWEST;
        constraints.insets = new Insets(0, 0, 0, 12);

        configureInput(nameField);
        nameField.putClientProperty("JTextField.placeholderText", "e.g. Egg");
        addFormField(fields, constraints, 0, "Ingredient Name", nameField);

        configureInput(quantityField);
        quantityField.putClientProperty("JTextField.placeholderText", "e.g. 500g");
        addFormField(fields, constraints, 1, "Quantity", quantityField);

        configureInput(purchaseDateSpinner);
        addFormField(fields, constraints, 2, "Purchase Date", purchaseDateSpinner);

        configureInput(storageBox);
        addFormField(fields, constraints, 3, "Storage Condition", storageBox);

        constraints.gridx = 4;
        constraints.gridy = 1;
        constraints.weightx = 0;
        constraints.fill = GridBagConstraints.NONE;
        constraints.anchor = GridBagConstraints.SOUTH;
        constraints.insets = new Insets(0, 0, 0, 0);
        StyledButton addButton = new StyledButton("Add Ingredient");
        addButton.addActionListener(event -> submitNewItem());
        fields.add(addButton, constraints);

        card.add(fields, BorderLayout.CENTER);

        formFeedback.setFont(UITheme.SMALL_FONT);
        formFeedback.setForeground(UITheme.TEXT_SECONDARY);
        card.add(formFeedback, BorderLayout.SOUTH);
        return card;
    }

    private RoundedPanel createInventoryCard() {
        RoundedPanel card = new RoundedPanel();
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel title = new JLabel("Pantry Inventory");
        title.setFont(UITheme.SECTION_FONT);
        title.setForeground(UITheme.TEXT_PRIMARY);
        heading.add(title, BorderLayout.WEST);

        JPanel headingActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headingActions.setOpaque(false);
        itemCountLabel.setFont(UITheme.SMALL_FONT);
        itemCountLabel.setForeground(UITheme.TEXT_SECONDARY);
        headingActions.add(itemCountLabel);

        JButton refreshButton = createIconButton(
                AppIcon.Type.REFRESH,
                "Refresh inventory",
                UITheme.TEXT_PRIMARY);
        refreshButton.addActionListener(event -> controller.listItems());
        headingActions.add(refreshButton);
        heading.add(headingActions, BorderLayout.EAST);
        card.add(heading, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scrollPane.getViewport().setBackground(UITheme.CARD_BG);

        JPanel emptyState = new JPanel();
        emptyState.setOpaque(false);
        emptyState.setLayout(new BoxLayout(emptyState, BoxLayout.Y_AXIS));
        emptyState.setBorder(BorderFactory.createEmptyBorder(46, 20, 46, 20));
        JLabel emptyIcon = new JLabel(new AppIcon(
                AppIcon.Type.PACKAGE, 42, UITheme.TEXT_SECONDARY));
        emptyIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel emptyTitle = new JLabel("Your pantry is empty");
        emptyTitle.setFont(UITheme.SECTION_FONT);
        emptyTitle.setForeground(UITheme.TEXT_PRIMARY);
        emptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel emptyText = new JLabel("Add your first ingredient using the form above.");
        emptyText.setFont(UITheme.BODY_FONT);
        emptyText.setForeground(UITheme.TEXT_SECONDARY);
        emptyText.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyState.add(Box.createVerticalGlue());
        emptyState.add(emptyIcon);
        emptyState.add(Box.createVerticalStrut(12));
        emptyState.add(emptyTitle);
        emptyState.add(Box.createVerticalStrut(6));
        emptyState.add(emptyText);
        emptyState.add(Box.createVerticalGlue());

        inventoryContent.setOpaque(false);
        inventoryContent.add(scrollPane, "table");
        inventoryContent.add(emptyState, "empty");
        card.add(inventoryContent, BorderLayout.CENTER);
        return card;
    }

    private void configureInventoryTable() {
        table.setAutoCreateRowSorter(true);
        table.getColumnModel().getColumn(0)
                .setCellRenderer(new IngredientCellRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(210);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);
        table.getColumnModel().getColumn(3)
                .setCellRenderer(new StorageConditionRenderer());
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setMaxWidth(120);
        table.getColumnModel().getColumn(4)
                .setCellRenderer(new ActionCellRenderer());
        table.getColumnModel().getColumn(4)
                .setCellEditor(new ActionCellEditor());
        if (table.getRowSorter() instanceof TableRowSorter<?> sorter) {
            sorter.setSortable(5, false);
        }
    }

    private static void addFormField(JPanel panel,
                                     GridBagConstraints constraints,
                                     int column,
                                     String labelText,
                                     JComponent input) {
        constraints.gridx = column;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        JLabel label = new JLabel(labelText);
        label.setFont(UITheme.SMALL_FONT.deriveFont(Font.BOLD));
        label.setForeground(UITheme.TEXT_PRIMARY);
        panel.add(label, constraints);

        constraints.gridy = 1;
        constraints.insets = new Insets(6, 0, 0, 12);
        panel.add(input, constraints);
        constraints.insets = new Insets(0, 0, 0, 12);
    }

    private static void configureInput(JComponent input) {
        input.setFont(UITheme.BODY_FONT);
        input.setPreferredSize(new Dimension(150, UITheme.INPUT_HEIGHT));
        input.setMinimumSize(new Dimension(100, UITheme.INPUT_HEIGHT));
    }

    static JSpinner createDateSpinner() {
        SpinnerDateModel model = new SpinnerDateModel();
        model.setValue(new Date());
        JSpinner spinner = new JSpinner(model);
        JSpinner.DateEditor editor =
                new JSpinner.DateEditor(spinner, "yyyy-MM-dd");
        editor.getFormat().setLenient(false);
        // Keep invalid text visible when the field loses focus. Otherwise the
        // formatter silently restores the previous value (usually today)
        // before the Add button can validate it.
        editor.getTextField().setFocusLostBehavior(
                JFormattedTextField.PERSIST);
        spinner.setEditor(editor);
        return spinner;
    }

    static LocalDate readDateSpinner(JSpinner spinner)
            throws ParseException {
        // Commit the text currently visible in the editor before reading the
        // model. With strict parsing enabled, impossible dates are rejected
        // instead of being silently normalized to another calendar date.
        spinner.commitEdit();
        return ((Date) spinner.getValue())
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    private void submitNewItem() {
        String name = nameField.getText().trim();
        String quantity = quantityField.getText().trim();
        LocalDate purchaseDate;

        try {
            purchaseDate = readDateSpinner(purchaseDateSpinner);
        } catch (ParseException exception) {
            showFormFeedback(
                    "Please enter a valid purchase date using yyyy-MM-dd.",
                    true);
            return;
        }

        if (purchaseDate.isAfter(LocalDate.now())) {
            showFormFeedback("Purchase date cannot be in the future.", true);
            return;
        }

        try {
            submittingAdd = true;
            controller.addItem(
                    name,
                    quantity,
                    (StorageCondition) storageBox.getSelectedItem(),
                    purchaseDate);
        } catch (IllegalArgumentException exception) {
            submittingAdd = false;
            showFormFeedback(exception.getMessage(), true);
        }
    }

    private void resetAddForm() {
        nameField.setText("");
        quantityField.setText("");
        purchaseDateSpinner.setValue(new Date());
        if (storageBox.getItemCount() > 0) {
            storageBox.setSelectedIndex(0);
        }
        nameField.requestFocusInWindow();
    }

    private void showFormFeedback(String message, boolean error) {
        formFeedback.setText(message == null || message.isBlank() ? " " : message);
        formFeedback.setForeground(error ? UITheme.ERROR : UITheme.SUCCESS);
    }

    private String formatQuantity(PantryItem item) {

        String quantity = item.getQuantity()
                .stripTrailingZeros()
                .toPlainString();

        String unit = item.getUnit();

        if ("pcs".equalsIgnoreCase(unit)) {
            return quantity;
        }

        return quantity + unit;
    }


    private void refreshTable() {
        tableModel.setRowCount(0);

        for (PantryItem item : viewModel.getItems()) {
            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getName(),
                    formatQuantity(item),
                    item.getPurchaseDate() == null
                            ? ""
                            : item.getPurchaseDate().toString(),
                    item.getStorageCondition(),
                    ""
            });
        }

        int itemCount = viewModel.getItems().size();
        itemCountLabel.setText(itemCount == 1 ? "1 item" : itemCount + " items");
        inventoryLayout.show(inventoryContent, itemCount == 0 ? "empty" : "table");
    }

    private void editItemAt(int viewRow) {
        PantryItem selectedItem = findItemAt(viewRow);
        if (selectedItem != null) {
            showItemDialog(selectedItem);
        }
    }

    private void deleteItemAt(int viewRow) {
        PantryItem selectedItem = findItemAt(viewRow);
        if (selectedItem == null) {
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Delete " + selectedItem.getName() + " from your pantry?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirmation == JOptionPane.YES_OPTION) {
            controller.removeItem(selectedItem.getId());
        }
    }

    private PantryItem findItemAt(int viewRow) {
        if (viewRow < 0 || viewRow >= table.getRowCount()) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        String id = tableModel.getValueAt(modelRow, 0).toString();
        for (PantryItem item : viewModel.getItems()) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return null;
    }

    private static JButton createIconButton(AppIcon.Type type,
                                            String tooltip,
                                            Color color) {
        JButton button = new JButton(new AppIcon(type, 18, color));
        button.setToolTipText(tooltip);
        button.setPreferredSize(new Dimension(34, 34));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 10));
        panel.setOpaque(false);
        return panel;
    }

    private static final class StorageConditionRenderer
            extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table,
                                                       Object value,
                                                       boolean selected,
                                                       boolean focused,
                                                       int row,
                                                       int column) {
            StatusBadge badge;
            if (value instanceof StorageCondition condition) {
                boolean isRefrigerated =
                        condition == StorageCondition.REFRIGERATION;

                String text = isRefrigerated
                        ? "Refrigeration"
                        : "Freezing";

                StatusBadge.Tone tone = isRefrigerated
                        ? StatusBadge.Tone.SUCCESS
                        : StatusBadge.Tone.INFO;

                badge = new StatusBadge(text, tone);

                AppIcon.Type iconType = isRefrigerated
                        ? AppIcon.Type.REFRIGERATOR
                        : AppIcon.Type.SNOWFLAKE;

                badge.setIcon(new AppIcon(
                        iconType, 16, badge.getForeground()));

                badge.setIconTextGap(6);
            } else {
                badge = new StatusBadge("Not set", StatusBadge.Tone.NEUTRAL);
            }

            JPanel wrapper = new JPanel(new GridBagLayout());
            wrapper.setBackground(selected
                    ? table.getSelectionBackground()
                    : table.getBackground());
            wrapper.add(badge);
            return wrapper;
        }
    }

    private static final class ActionCellRenderer implements TableCellRenderer {

        private final JPanel panel = createActionPanel();

        private ActionCellRenderer() {
            panel.add(createIconButton(
                    AppIcon.Type.EDIT, "Edit ingredient", UITheme.PRIMARY));
            panel.add(createIconButton(
                    AppIcon.Type.DELETE, "Delete ingredient", UITheme.ERROR));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table,
                                                       Object value,
                                                       boolean selected,
                                                       boolean focused,
                                                       int row,
                                                       int column) {
            panel.setBackground(selected ? table.getSelectionBackground() : table.getBackground());
            panel.setOpaque(true);
            return panel;
        }
    }

    private final class ActionCellEditor extends AbstractCellEditor
            implements TableCellEditor {

        private final JPanel panel = createActionPanel();
        private int editingViewRow = -1;

        private ActionCellEditor() {
            JButton editButton = createIconButton(
                    AppIcon.Type.EDIT, "Edit ingredient", UITheme.PRIMARY);
            JButton deleteButton = createIconButton(
                    AppIcon.Type.DELETE, "Delete ingredient", UITheme.ERROR);
            editButton.addActionListener(event -> performAction(true));
            deleteButton.addActionListener(event -> performAction(false));
            panel.add(editButton);
            panel.add(deleteButton);
        }

        private void performAction(boolean edit) {
            int row = editingViewRow;
            fireEditingStopped();
            if (edit) {
                editItemAt(row);
            } else {
                deleteItemAt(row);
            }
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }

        @Override
        public Component getTableCellEditorComponent(JTable table,
                                                     Object value,
                                                     boolean selected,
                                                     int row,
                                                     int column) {
            editingViewRow = row;
            panel.setBackground(table.getSelectionBackground());
            panel.setOpaque(true);
            return panel;
        }
    }


    private void showItemDialog(PantryItem existingItem) {

        boolean editing = existingItem != null;

        JTextField nameField = new JTextField(
                editing ? existingItem.getName() : "", 15);

        JTextField quantityField = new JTextField(
                editing ? formatQuantity(existingItem) : "", 15);

        JComboBox<StorageCondition> storageBox =
                new JComboBox<>(StorageCondition.values());

        if (editing && existingItem.getStorageCondition() != null) {
            storageBox.setSelectedItem(
                    existingItem.getStorageCondition());
        }

        JTextField purchaseField = new JTextField(
                editing && existingItem.getPurchaseDate() != null
                        ? existingItem.getPurchaseDate().toString()
                        : "", 15);

        JPanel panel = new JPanel(
                new GridLayout(4, 2, 8, 8));

        panel.add(new JLabel("Ingredient:"));
        panel.add(nameField);

        panel.add(new JLabel("Quantity (e.g. 500ml, 3):"));
        panel.add(quantityField);

        panel.add(new JLabel("Storage condition:"));
        panel.add(storageBox);

        panel.add(new JLabel("Purchase date (yyyy-MM-dd):"));
        panel.add(purchaseField);

        while (true) {
            int result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    editing ? "Edit Item" : "Add Item",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            try {
                String name = nameField.getText().trim();
                String quantity = quantityField.getText().trim();

                String purchaseText =
                        purchaseField.getText().trim();

                if (purchaseText.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Please enter a purchase date.");
                }

                LocalDate purchaseDate =
                        LocalDate.parse(purchaseText);

                if (purchaseDate.isAfter(LocalDate.now())) {
                    throw new IllegalArgumentException(
                            "Purchase date cannot be in the future.");
                }

                StorageCondition condition =
                        (StorageCondition)
                                storageBox.getSelectedItem();

                if (editing) {
                    controller.updateItem(
                            existingItem.getId(),
                            name,
                            quantity,
                            condition,
                            purchaseDate
                    );
                } else {
                    controller.addItem(
                            name,
                            quantity,
                            condition,
                            purchaseDate
                    );
                }

                return;

            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Date must use yyyy-MM-dd format.",
                        "Invalid Date",
                        JOptionPane.ERROR_MESSAGE
                );

            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Invalid Input",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}
