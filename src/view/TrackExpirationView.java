package view;

import entity.PantryItem;
import entity.StorageCondition;
import interface_adapter.track_expiration.TrackExpirationController;
import interface_adapter.track_expiration.TrackExpirationViewModel;
import use_case.track_expiration.ExpirationResult;
import use_case.track_expiration.ShelfLifeEstimate;
import entity.StorageCondition;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import javax.swing.table.DefaultTableCellRenderer;

public class TrackExpirationView extends JPanel {

    private final TrackExpirationController controller;
    private final TrackExpirationViewModel viewModel;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public TrackExpirationView(
            TrackExpirationController controller,
            TrackExpirationViewModel viewModel) {

        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15));

        JLabel title = new JLabel(
                "Track Ingredient Expiration Dates");

        title.setFont(new Font("Arial", Font.BOLD, 22));
        add(title, BorderLayout.NORTH);

        String[] columns = {
                "Ingredient",
                "Quantity",
                "Expiration Date",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);


        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                Component cell = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                int modelRow = table.convertRowIndexToModel(row);

                String status = table.getModel()
                        .getValueAt(modelRow, 3)
                        .toString();

                if ("Expired".equals(status)) {
                    cell.setBackground(Color.LIGHT_GRAY);
                    cell.setForeground(Color.BLACK);

                } else if ("Expiring Soon".equals(status)) {
                    cell.setBackground(new Color(255, 200, 200));
                    cell.setForeground(Color.BLACK);

                } else {
                    cell.setBackground(Color.WHITE);
                    cell.setForeground(Color.BLACK);
                }

                return cell;
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton checkButton =
                new JButton("Check Expiration");

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        buttonPanel.add(checkButton);
        add(buttonPanel, BorderLayout.SOUTH);

        checkButton.addActionListener(
                e -> controller.checkExpiration());

        viewModel.addPropertyChangeListener(evt -> {

            switch (evt.getPropertyName()) {
                case "results":
                    refreshTable();
                    break;

                case "errorMessage":
                    String message =
                            viewModel.getErrorMessage();

                    if (message != null
                            && !message.isEmpty()) {

                        JOptionPane.showMessageDialog(
                                this,
                                message,
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                    break;

                default:
                    break;
            }
        });

        controller.checkExpiration();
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

        for (ExpirationResult result
                : viewModel.getResults()) {

            PantryItem item = result.getItem();

            String status;

            switch (result.getStatus()) {
                case EXPIRED:
                    status = "Expired";
                    break;

                case EXPIRING_SOON:
                    status = "Expiring Soon";
                    break;

                case SAFE:
                    status = "No Warning";
                    break;

                default:
                    status = "Unknown";
            }

            String dateText =
                    result.getExpirationDate() == null
                            ? "Unknown"
                            : result.getExpirationDate().toString();

            tableModel.addRow(new Object[]{
                    item.getName(),
                    formatQuantity(item),
                    dateText,
                    status
            });
        }
    }
}
