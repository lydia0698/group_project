package view;

import entity.PantryItem;
import interface_adapter.track_expiration.TrackExpirationController;
import interface_adapter.track_expiration.TrackExpirationViewModel;
import use_case.track_expiration.ExpirationResult;
import view.components.IngredientEmojiMapper;
import view.theme.UITheme;
import view.components.AppIcon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class TrackExpirationView extends JPanel {

    private static final Color BG = UITheme.PAGE_BG;
    private static final Color DARK = UITheme.TEXT_PRIMARY;
    private static final Color MUTED = UITheme.TEXT_SECONDARY;
    private static final Color GREEN = UITheme.PRIMARY;

    // Expired = grey, expiring soon = red.
    private static final Color RED = new Color(174, 39, 45);
    private static final Color GRAY = new Color(100, 105, 110);
    private static final Color AMBER = new Color(145, 105, 39);

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "MMM d, yyyy", Locale.ENGLISH);

    private final TrackExpirationController controller;
    private final TrackExpirationViewModel viewModel;

    private final JLabel expiredCount = countLabel();
    private final JLabel soonCount = countLabel();
    private final JLabel safeCount = countLabel();
    private final JLabel unknownCount = countLabel();

    private final JTextField searchField = new JTextField();
    private final JPanel resultsPanel = new JPanel();

    private boolean hasChecked = false;

    public TrackExpirationView(
            TrackExpirationController controller,
            TrackExpirationViewModel viewModel) {

        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new BorderLayout(0, 18));
        setBackground(BG);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // Header and summary cards.
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        top.add(createHeader());
        top.add(Box.createVerticalStrut(22));
        top.add(createSummary());

        add(top, BorderLayout.NORTH);

        // Main content fills the entire width.
        JPanel main = new JPanel(new BorderLayout(0, 12));
        main.setOpaque(false);

        main.add(createSearchBar(), BorderLayout.NORTH);

        resultsPanel.setOpaque(false);
        resultsPanel.setLayout(
                new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));

        JScrollPane resultScroll =
                new JScrollPane(resultsPanel);

        resultScroll.setBorder(null);
        resultScroll.getViewport().setBackground(BG);
        resultScroll.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        resultScroll.getVerticalScrollBar()
                .setUnitIncrement(20);

        main.add(resultScroll, BorderLayout.CENTER);

        add(main, BorderLayout.CENTER);

        // Filter ingredient cards when text changes.
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        renderResults();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        renderResults();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        renderResults();
                    }
                }
        );

        // Listen for UC4 results.
        viewModel.addPropertyChangeListener(evt -> {

            if ("results".equals(evt.getPropertyName())) {
                hasChecked = true;
                SwingUtilities.invokeLater(this::renderResults);

            } else if ("errorMessage".equals(
                    evt.getPropertyName())) {

                String message = viewModel.getErrorMessage();

                if (message != null && !message.isBlank()) {
                    SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(
                                    this,
                                    message,
                                    "Expiration Error",
                                    JOptionPane.ERROR_MESSAGE
                            )
                    );
                }
            }
        });

        showEmptyState(
                "Click Check Expiration to see your ingredient freshness.");
    }

    // ---------------------------------------------------------
    // Header
    // ---------------------------------------------------------

    private JPanel createHeader() {

        JPanel header = new JPanel(
                new BorderLayout(12, 0));

        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(
                new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(
                "Expiration Tracking");

        title.setFont(UITheme.TITLE_FONT);
        title.setForeground(DARK);

        JLabel subtitle = new JLabel(
                "Check the freshness of your ingredients "
                        + "and reduce food waste.");

        subtitle.setFont(UITheme.BODY_FONT);
        subtitle.setForeground(MUTED);

        titles.add(title);
        titles.add(Box.createVerticalStrut(6));
        titles.add(subtitle);

        JButton checkButton =
                new JButton("↻  Check Expiration");

        checkButton.setFont(UITheme.BUTTON_FONT);
        checkButton.setForeground(Color.WHITE);
        checkButton.setBackground(GREEN);
        checkButton.setFocusPainted(false);

        checkButton.putClientProperty(
                "JButton.buttonType", "roundRect");

        checkButton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        checkButton.setPreferredSize(
                new Dimension(192, 45));

        // Manual refresh only.
        checkButton.addActionListener(
                e -> controller.checkExpiration());

        header.add(titles, BorderLayout.CENTER);
        header.add(checkButton, BorderLayout.EAST);

        return header;
    }

    // ---------------------------------------------------------
    // Summary cards
    // ---------------------------------------------------------

    private JPanel createSummary() {

        JPanel row = new JPanel(
                new GridLayout(1, 4, 12, 0));

        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        row.add(summaryCard(
                "Expired",
                expiredCount,
                new Color(236, 237, 238),
                GRAY
        ));

        row.add(summaryCard(
                "Expiring Soon",
                soonCount,
                new Color(250, 229, 229),
                RED
        ));

        row.add(summaryCard(
                "No Warning",
                safeCount,
                new Color(232, 244, 226),
                GREEN
        ));

        row.add(summaryCard(
                "Unknown",
                unknownCount,
                new Color(246, 239, 223),
                AMBER
        ));

        return row;
    }

    private static JLabel countLabel() {

        JLabel count = new JLabel("—");

        count.setFont(
                new Font(
                        UITheme.FONT_FAMILY,
                        Font.BOLD,
                        27
                )
        );

        return count;
    }

    private JPanel summaryCard(
            String title,
            JLabel count,
            Color background,
            Color textColor) {

        RoundedPanel panel =
                new RoundedPanel(background, 18);

        panel.setLayout(
                new BorderLayout(4, 2));

        panel.setBorder(
                new EmptyBorder(14, 18, 14, 18));

        count.setForeground(textColor);

        JLabel label = new JLabel(title);
        label.setFont(UITheme.BODY_FONT);
        label.setForeground(DARK);

        panel.add(count, BorderLayout.CENTER);
        panel.add(label, BorderLayout.SOUTH);

        panel.setPreferredSize(
                new Dimension(125, 90));

        return panel;
    }

    // ---------------------------------------------------------
    // Search bar
    // ---------------------------------------------------------

    private JPanel createSearchBar() {

        RoundedPanel searchCard =
                new RoundedPanel(Color.WHITE, 15);

        searchCard.setLayout(
                new BorderLayout());

        searchCard.setBorder(
                new EmptyBorder(8, 14, 8, 14));

        JLabel searchIcon = new JLabel("⌕  ");
        searchIcon.setForeground(GREEN);
        searchIcon.setFont(UITheme.SECTION_FONT);

        searchField.setBorder(null);
        searchField.setFont(UITheme.BODY_FONT);
        searchField.setOpaque(false);

        searchField.putClientProperty(
                "JTextField.placeholderText",
                "Search ingredients..."
        );

        searchCard.add(
                searchIcon, BorderLayout.WEST);

        searchCard.add(
                searchField, BorderLayout.CENTER);

        searchCard.setPreferredSize(
                new Dimension(200, 48));

        return searchCard;
    }

    // ---------------------------------------------------------
    // Render expiration results
    // ---------------------------------------------------------

    private void renderResults() {

        if (!hasChecked) {
            showEmptyState(
                    "Click Check Expiration to see your ingredient freshness.");
            return;
        }

        List<ExpirationResult> results =
                viewModel.getResults();

        // Update the summary numbers.
        expiredCount.setText(
                String.valueOf(count(
                        results,
                        ExpirationResult.Status.EXPIRED
                ))
        );

        soonCount.setText(
                String.valueOf(count(
                        results,
                        ExpirationResult.Status.EXPIRING_SOON
                ))
        );

        safeCount.setText(
                String.valueOf(count(
                        results,
                        ExpirationResult.Status.SAFE
                ))
        );

        unknownCount.setText(
                String.valueOf(count(
                        results,
                        ExpirationResult.Status.UNKNOWN
                ))
        );

        String query = searchField.getText()
                .strip()
                .toLowerCase(Locale.ROOT);

        List<ExpirationResult> filtered =
                new ArrayList<>();

        for (ExpirationResult result : results) {

            if (result.getItem()
                    .getName()
                    .toLowerCase(Locale.ROOT)
                    .contains(query)) {

                filtered.add(result);
            }
        }

        // Sort by expiration date.
        filtered.sort(
                Comparator.comparing(
                        ExpirationResult::getExpirationDate,
                        Comparator.nullsLast(
                                Comparator.naturalOrder())
                )
        );

        resultsPanel.removeAll();

        if (filtered.isEmpty()) {

            String message = results.isEmpty()
                    ? "No ingredients found. "
                    + "Add ingredients in Pantry Inventory."
                    : "No ingredients match your search.";

            showEmptyState(message);
            return;
        }

        // Grey: expired.
        addGroup(
                filtered,
                ExpirationResult.Status.EXPIRED,
                "Already Expired",
                new Color(236, 237, 238),
                GRAY
        );

        // Red: expiring soon.
        addGroup(
                filtered,
                ExpirationResult.Status.EXPIRING_SOON,
                "Expiring Soon",
                new Color(250, 229, 229),
                RED
        );

        // Green: safe.
        addGroup(
                filtered,
                ExpirationResult.Status.SAFE,
                "No Warning",
                new Color(232, 244, 226),
                GREEN
        );

        // Beige: unknown date.
        addGroup(
                filtered,
                ExpirationResult.Status.UNKNOWN,
                "Unknown",
                new Color(246, 239, 223),
                AMBER
        );

        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    private static int count(
            List<ExpirationResult> results,
            ExpirationResult.Status status) {

        int count = 0;

        for (ExpirationResult result : results) {

            if (result.getStatus() == status) {
                count++;
            }
        }

        return count;
    }

    // ---------------------------------------------------------
    // Group cards by expiration status
    // ---------------------------------------------------------

    private void addGroup(
            List<ExpirationResult> filtered,
            ExpirationResult.Status status,
            String title,
            Color groupBackground,
            Color accent) {

        List<ExpirationResult> group =
                new ArrayList<>();

        for (ExpirationResult result : filtered) {

            if (result.getStatus() == status) {
                group.add(result);
            }
        }

        if (group.isEmpty()) {
            return;
        }

        JPanel wrapper = new JPanel(
                new BorderLayout(0, 10));

        wrapper.setOpaque(false);
        wrapper.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        wrapper.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        Integer.MAX_VALUE
                )
        );

        // Group heading.
        RoundedPanel heading =
                new RoundedPanel(groupBackground, 14);

        heading.setLayout(
                new BorderLayout());

        heading.setBorder(
                new EmptyBorder(10, 14, 10, 14));

        JLabel name = new JLabel(
                title + " (" + group.size() + ")");

        name.setFont(UITheme.SECTION_FONT);
        name.setForeground(accent);

        heading.add(name, BorderLayout.WEST);
        wrapper.add(heading, BorderLayout.NORTH);

        // Two ingredient cards per row.
        JPanel cards = new JPanel(
                new GridLayout(0, 2, 12, 12));

        cards.setOpaque(false);

        for (ExpirationResult result : group) {

            cards.add(createIngredientCard(
                    result,
                    groupBackground,
                    accent
            ));
        }

        if (group.size() % 2 != 0) {

            JPanel filler = new JPanel();
            filler.setOpaque(false);

            cards.add(filler);
        }

        wrapper.add(cards, BorderLayout.CENTER);

        resultsPanel.add(wrapper);
        resultsPanel.add(
                Box.createVerticalStrut(18));
    }

    // ---------------------------------------------------------
    // Individual ingredient card
    // ---------------------------------------------------------

    private JPanel createIngredientCard(
            ExpirationResult result,
            Color tint,
            Color accent) {

        PantryItem item = result.getItem();

        RoundedPanel card =
                new RoundedPanel(Color.WHITE, 16);

        card.setLayout(
                new BorderLayout(12, 8));

        card.setBorder(
                new EmptyBorder(14, 18, 14, 18));

        card.setPreferredSize(
                new Dimension(250, 170));

        // Ingredient name.
        JLabel ingredient =
                new JLabel(item.getName());

        ingredient.setFont(UITheme.BUTTON_FONT);
        ingredient.setForeground(DARK);

        card.add(
                ingredient,
                BorderLayout.NORTH
        );

        // Same emoji mapper used by UC1.
        JLabel foodIcon = new JLabel(
                IngredientEmojiMapper.emojiFor(
                        item.getName()),
                SwingConstants.CENTER
        );

        foodIcon.setFont(
                new Font(
                        "Apple Color Emoji",
                        Font.PLAIN,
                        32
                )
        );

        foodIcon.setPreferredSize(
                new Dimension(55, 55));

        card.add(
                foodIcon,
                BorderLayout.WEST
        );

        // Quantity and expiration date.
        JPanel details = new JPanel();
        details.setOpaque(false);

        details.setLayout(
                new BoxLayout(
                        details,
                        BoxLayout.Y_AXIS
                )
        );

        JLabel quantity = new JLabel(
                "Quantity: " + formatQuantity(item));

        quantity.setFont(UITheme.SMALL_FONT);
        quantity.setForeground(MUTED);

        details.add(quantity);
        details.add(Box.createVerticalStrut(4));

        String dateText;

        if (result.getExpirationDate() == null) {
            dateText = "Expiration: Unknown";
        } else {
            dateText = "Expiration: "
                    + result.getExpirationDate()
                    .format(DATE_FORMAT);
        }

        JLabel date = new JLabel(dateText);
        date.setFont(UITheme.SMALL_FONT);
        date.setForeground(DARK);

        details.add(date);

        card.add(
                details,
                BorderLayout.CENTER
        );

        // Status badge.
        JPanel footer = new JPanel(
                new FlowLayout(
                        FlowLayout.LEFT, 0, 0));

        footer.setOpaque(false);

        JLabel badge = new JLabel(
                statusText(result.getStatus()));

        badge.setFont(UITheme.SMALL_FONT);
        badge.setForeground(accent);
        badge.setOpaque(true);
        badge.setBackground(tint);

        badge.setBorder(
                new EmptyBorder(4, 10, 4, 10));


        footer.add(badge);

        // Only Unknown ingredients get an Edit button.
        if (result.getStatus()
                == ExpirationResult.Status.UNKNOWN) {

            JButton editButton =
                    new JButton("Edit Expiration Date");

            editButton.setFont(UITheme.SMALL_FONT);
            editButton.setForeground(Color.WHITE);
            editButton.setBackground(GREEN);
            editButton.setFocusPainted(false);

            editButton.putClientProperty(
                    "JButton.buttonType", "roundRect");

            editButton.addActionListener(
                    e -> showEditExpirationDialog(item));

            footer.add(Box.createHorizontalStrut(12));
            footer.add(editButton);
        }

        // Only expired ingredients get a trash bin button.
        if (result.getStatus()
                == ExpirationResult.Status.EXPIRED) {

            JButton deleteButton = new JButton(
                    new AppIcon(AppIcon.Type.DELETE, 18, UITheme.ERROR));

            deleteButton.setToolTipText("Delete expired ingredient");
            deleteButton.setPreferredSize(new Dimension(34, 34));
            deleteButton.setFocusPainted(false);
            deleteButton.setBorderPainted(false);
            deleteButton.setContentAreaFilled(false);
            deleteButton.setCursor(
                    Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            deleteButton.addActionListener(
                    e -> confirmDeleteIngredient(item));

            footer.add(Box.createHorizontalStrut(12));
            footer.add(deleteButton);
        }

        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    // ---------------------------------------------------------
    // Formatting
    // ---------------------------------------------------------

    private static String statusText(
            ExpirationResult.Status status) {

        return switch (status) {
            case EXPIRED -> "Expired";
            case EXPIRING_SOON -> "Expiring Soon";
            case SAFE -> "No Warning";
            case UNKNOWN -> "Unknown";
        };
    }

    // Same quantity formatting as UC1.
    private static String formatQuantity(
            PantryItem item) {

        String quantity = item.getQuantity()
                .stripTrailingZeros()
                .toPlainString();

        String unit = item.getUnit();

        if (unit == null
                || "pcs".equalsIgnoreCase(unit)) {

            return quantity;
        }

        return quantity + unit;
    }


    private void showEditExpirationDialog(PantryItem item) {

        JTextField dateField = new JTextField(15);

        JPanel panel = new JPanel(new GridLayout(3, 1, 5, 8));

        panel.add(new JLabel(
                "Ingredient: " + item.getName()));

        panel.add(new JLabel(
                "Enter expiration date (yyyy-MM-dd):"));

        panel.add(dateField);

        while (true) {

            int result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Edit Expiration Date",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            try {

                String dateText = dateField.getText().trim();

                if (dateText.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Please enter an expiration date.");
                }

                LocalDate newDate = LocalDate.parse(dateText);

                controller.updateExpirationDate(
                        item.getId(),
                        newDate
                );

                return;

            } catch (DateTimeParseException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please use yyyy-MM-dd format, "
                                + "for example 2026-12-15.",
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

    /**
     * Asks the user to confirm deletion of an expired ingredient.
     *
     * @param item the ingredient to delete
     */
    private void confirmDeleteIngredient(PantryItem item) {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete "
                        + item.getName()
                        + " from your pantry?",
                "Delete Expired Ingredient",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            controller.deleteExpiredIngredient(item.getId());
        }
    }

    // ---------------------------------------------------------
    // Empty state
    // ---------------------------------------------------------

    private void showEmptyState(String message) {

        resultsPanel.removeAll();

        JLabel empty = new JLabel(
                message,
                SwingConstants.CENTER
        );

        empty.setFont(UITheme.BODY_FONT);
        empty.setForeground(MUTED);
        empty.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        empty.setBorder(
                new EmptyBorder(45, 8, 45, 8));

        resultsPanel.add(empty);

        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    // ---------------------------------------------------------
    // Rounded panel component
    // ---------------------------------------------------------

    private static class RoundedPanel
            extends JPanel {

        private final Color fill;
        private final int radius;

        RoundedPanel(Color fill, int radius) {
            this.fill = fill;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 =
                    (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(fill);

            g2.fillRoundRect(
                    0,
                    0,
                    getWidth(),
                    getHeight(),
                    radius,
                    radius
            );

            g2.dispose();
        }
    }
}
