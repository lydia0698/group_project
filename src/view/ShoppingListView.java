package view;

import interface_adapter.search_shopping_recipes.ShoppingSearchOption;
import interface_adapter.generate_shopping_list.GenerateShoppingListController;
import interface_adapter.common.BackgroundTaskExecutor;
import interface_adapter.generate_shopping_list.GenerateShoppingListViewModel;
import interface_adapter.search_shopping_recipes.SearchShoppingRecipesController;
import interface_adapter.search_shopping_recipes.SearchShoppingRecipesViewModel;
import view.components.AppIcon;
import view.components.PageHeader;
import view.components.RoundedPanel;
import view.components.StyledButton;
import view.theme.UITheme;
import interface_adapter.generate_shopping_list.ShoppingListRow;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import view.components.ShoppingQuantityDialog;
import java.util.Map;
import java.util.LinkedHashMap;
import java.awt.datatransfer.StringSelection;
import javax.swing.table.TableRowSorter;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ShoppingListView extends JPanel {

    private final GenerateShoppingListViewModel viewModel;
    private final SearchShoppingRecipesViewModel searchViewModel;

    private final JTextField queryField = new JTextField();

    private final JButton searchButton = new StyledButton(
            "Search Recipes",
            new AppIcon(AppIcon.Type.SEARCH, 18, Color.WHITE),
            StyledButton.Variant.PRIMARY);

    private final JComboBox<RecipeOption> recipeBox =
            new JComboBox<>();

    private final JButton generateButton = new StyledButton(
            "Generate Shopping List",
            new AppIcon(
                    AppIcon.Type.SHOPPING_CART, 18, Color.WHITE),
            StyledButton.Variant.PRIMARY);

    private final Map<String, String> confirmedAmounts =
            new LinkedHashMap<>();

    private final JButton confirmButton = new StyledButton(
            "Confirm Quantity",
            StyledButton.Variant.SECONDARY);

    private final JButton copyButton = new StyledButton(
            "Copy List",
            StyledButton.Variant.SECONDARY);

    private final javax.swing.Timer copyFeedbackTimer =
            new javax.swing.Timer(
                    1800,
                    event -> copyButton.setText("Copy List"));

    private final JPanel searchSection =
            new JPanel(new BorderLayout());

    private JPanel expandedSearchCard;
    private JPanel collapsedSearchCard;

    private final JLabel selectedRecipeLabel = new JLabel();

    private final JButton changeRecipeButton = new StyledButton(
            "Change Recipe",
            StyledButton.Variant.SECONDARY);

    private final JButton backToListButton = new StyledButton(
            "Back to list",
            StyledButton.Variant.SECONDARY);

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "Ingredient",
                            "Required",
                            "In pantry",
                            "To buy",
                            "Purchased"
                    },
                    0) {

                @Override
                public Class<?> getColumnClass(int column) {
                    return column == 4
                            ? Boolean.class
                            : String.class;
                }

                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 4;
                }
            };

    private final TableRowSorter<DefaultTableModel> rowSorter =
            new TableRowSorter<>(tableModel);

    private final JComboBox<String> filterBox =
            new JComboBox<>(new String[]{
                    "All",
                    "Unpurchased",
                    "Needs confirmation"
            });

    private final JTable ingredientTable = new JTable(tableModel);

    private final JLabel resultLabel =
            new JLabel("Shopping list");

    private final JLabel searchStatusLabel = new JLabel();
    private final JTextArea statusArea = new JTextArea(2, 30);
    private final JLabel itemCountLabel = new JLabel("0 items");

    private final CardLayout resultLayout = new CardLayout();
    private final JPanel resultContent =
            new JPanel(resultLayout);

    private final JLabel emptyTitle = new JLabel();
    private final JLabel emptyDescription = new JLabel();

    private final BackgroundTaskExecutor backgroundExecutor;

    public ShoppingListView(
            GenerateShoppingListController controller,
            GenerateShoppingListViewModel viewModel,
            SearchShoppingRecipesController searchController,
            SearchShoppingRecipesViewModel searchViewModel,
            BackgroundTaskExecutor backgroundExecutor) {

        this.backgroundExecutor = backgroundExecutor;
        this.viewModel = viewModel;
        this.searchViewModel = searchViewModel;
        copyFeedbackTimer.setRepeats(false);
        tableModel.addTableModelListener(event -> {
            if (event.getType()
                    == javax.swing.event.TableModelEvent.UPDATE
                    && event.getColumn() == 4) {

                int rowIndex = event.getFirstRow();

                if (rowIndex >= 0
                        && rowIndex < tableModel.getRowCount()) {
                    viewModel.setPurchased(
                            rowIndex,
                            Boolean.TRUE.equals(
                                    tableModel.getValueAt(rowIndex, 4)));
                }

                copyFeedbackTimer.stop();
                copyButton.setText("Copy List");

                SwingUtilities.invokeLater(() -> {
                    applyListFilter();
                    refreshResultState();
                    refreshControls();
                });
            }
        });

        setLayout(
                new BorderLayout(0, UITheme.COMPONENT_GAP));

        setBackground(UITheme.PAGE_BG);

        setBorder(BorderFactory.createEmptyBorder(
                UITheme.PAGE_PADDING,
                UITheme.PAGE_PADDING,
                UITheme.PAGE_PADDING,
                UITheme.PAGE_PADDING));

        JPanel top = new JPanel(
                new BorderLayout(0, UITheme.COMPONENT_GAP));
        top.setOpaque(false);

        top.add(
                new PageHeader(
                        "Shopping List",
                        "Find a recipe and see what you need to buy."),
                BorderLayout.NORTH);

        top.add(createSearchSection(), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(createResultsCard(), BorderLayout.CENTER);

        recipeBox.addActionListener(event -> {
            setSearchExpanded(true);
            confirmedAmounts.clear();
            filterBox.setSelectedIndex(0);
            viewModel.setResult("", List.of(), "");
            refreshControls();
        });

        searchButton.addActionListener(event -> {
            if (!isBusy()) {
                confirmedAmounts.clear();
                viewModel.setResult("", List.of(), "");
                String query = queryField.getText();
                searchViewModel.startLoading();
                backgroundExecutor.execute(
                        () -> searchController.search(query),
                        failure -> searchViewModel.setError(
                                "Unable to search recipes. Please try again."));
            }
        });

        queryField.addActionListener(event -> {
            if (searchButton.isEnabled()) {
                searchButton.doClick();
            }
        });

        generateButton.addActionListener(event -> {
            RecipeOption selected =
                    (RecipeOption) recipeBox.getSelectedItem();

            if (selected != null && !isBusy()) {
                String recipeId = selected.id;
                Map<String, String> snapshot = Map.copyOf(confirmedAmounts);
                viewModel.startLoading(false);
                backgroundExecutor.execute(
                        () -> controller.generate(recipeId, snapshot),
                        failure -> viewModel.setError(
                                "Unable to generate the shopping list. Please try again."));
            }
        });

        ingredientTable.getSelectionModel().addListSelectionListener(
                event -> refreshControls());

        confirmButton.addActionListener(
                event -> showQuantityConfirmation(controller));

        copyButton.addActionListener(
                event -> copyShoppingList());

        changeRecipeButton.addActionListener(event -> {
            setSearchExpanded(true);
            queryField.requestFocusInWindow();
        });

        backToListButton.addActionListener(
                event -> setSearchExpanded(false));

        filterBox.addActionListener(event -> {
            if (ingredientTable.isEditing()
                    && !ingredientTable.getCellEditor()
                    .stopCellEditing()) {
                return;
            }

            copyFeedbackTimer.stop();
            copyButton.setText("Copy List");

            applyListFilter();
            refreshResultState();
            refreshControls();
        });

        viewModel.addPropertyChangeListener(event -> {
            if (GenerateShoppingListViewModel.PURCHASES_CHANGED
                    .equals(event.getPropertyName())) {

                refreshPurchaseProgress();
                ingredientTable.repaint();

            } else {
                refreshFromViewModel();
            }
        });

        searchViewModel.addPropertyChangeListener(
                event -> refreshFromSearchViewModel());

        refreshFromSearchViewModel();
        refreshFromViewModel();
    }

    private JPanel createSearchSection() {
        searchSection.setOpaque(false);

        expandedSearchCard = createSearchCard();
        collapsedSearchCard = createCollapsedSearchCard();

        searchSection.add(
                expandedSearchCard,
                BorderLayout.CENTER);

        return searchSection;
    }

    private RoundedPanel createCollapsedSearchCard() {
        RoundedPanel card = new RoundedPanel();
        card.setLayout(new BorderLayout(16, 0));

        card.setBorder(BorderFactory.createEmptyBorder(
                14, 20, 14, 20));

        JLabel caption = new JLabel("Selected recipe");
        caption.setFont(UITheme.SMALL_FONT);
        caption.setForeground(UITheme.TEXT_SECONDARY);

        selectedRecipeLabel.setFont(UITheme.SECTION_FONT);
        selectedRecipeLabel.setForeground(UITheme.TEXT_PRIMARY);

        JPanel text = new JPanel(new BorderLayout(0, 4));
        text.setOpaque(false);

        text.add(caption, BorderLayout.NORTH);
        text.add(selectedRecipeLabel, BorderLayout.CENTER);

        card.add(text, BorderLayout.CENTER);
        card.add(changeRecipeButton, BorderLayout.EAST);

        return card;
    }

    private void setSearchExpanded(boolean expanded) {
        if (!expanded && viewModel.getRecipeName().isEmpty()) {
            return;
        }

        JPanel target = expanded
                ? expandedSearchCard
                : collapsedSearchCard;

        if (searchSection.getComponentCount() > 0
                && searchSection.getComponent(0) == target) {
            return;
        }

        searchSection.removeAll();
        searchSection.add(target, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    private RoundedPanel createSearchCard() {
        RoundedPanel card = new RoundedPanel();
        card.setLayout(new BorderLayout(0, 12));

        card.setBorder(BorderFactory.createEmptyBorder(
                18, 20, 18, 20));

        JLabel heading = new JLabel("Choose a recipe");
        heading.setFont(UITheme.SECTION_FONT);
        heading.setForeground(UITheme.TEXT_PRIMARY);

        JPanel headingRow = new JPanel(new BorderLayout(12, 0));
        headingRow.setOpaque(false);

        backToListButton.setVisible(false);

        headingRow.add(heading, BorderLayout.CENTER);
        headingRow.add(backToListButton, BorderLayout.EAST);

        card.add(headingRow, BorderLayout.NORTH);

        queryField.setFont(UITheme.BODY_FONT);
        queryField.putClientProperty(
                "JTextField.placeholderText",
                "e.g. chicken, pasta, soup");

        queryField.setPreferredSize(
                new Dimension(180, UITheme.INPUT_HEIGHT));

        recipeBox.setFont(UITheme.BODY_FONT);
        recipeBox.setPreferredSize(
                new Dimension(180, UITheme.INPUT_HEIGHT));
        recipeBox.setMaximumRowCount(8);

        JPanel rows = new JPanel(
                new GridLayout(2, 1, 0, 12));
        rows.setOpaque(false);

        rows.add(createControlRow(
                "Recipe name", queryField, searchButton));

        rows.add(createControlRow(
                "Select recipe", recipeBox, generateButton));

        card.add(rows, BorderLayout.CENTER);

        searchStatusLabel.setFont(UITheme.SMALL_FONT);
        card.add(searchStatusLabel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createControlRow(
            String text,
            JComponent field,
            JButton button) {

        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);

        JLabel caption = new JLabel(text);
        caption.setFont(
                UITheme.SMALL_FONT.deriveFont(Font.BOLD));
        caption.setForeground(UITheme.TEXT_PRIMARY);

        caption.setPreferredSize(
                new Dimension(100, UITheme.INPUT_HEIGHT));

        row.add(caption, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        row.add(button, BorderLayout.EAST);

        return row;
    }

    private RoundedPanel createResultsCard() {
        RoundedPanel card = new RoundedPanel();
        card.setLayout(new BorderLayout(0, 14));

        card.setBorder(BorderFactory.createEmptyBorder(
                20, 20, 16, 20));

        JPanel heading = new JPanel(new BorderLayout(12, 0));
        heading.setOpaque(false);

        resultLabel.setFont(UITheme.SECTION_FONT);
        resultLabel.setForeground(UITheme.TEXT_PRIMARY);
        heading.add(resultLabel, BorderLayout.CENTER);

        itemCountLabel.setFont(UITheme.SMALL_FONT);
        itemCountLabel.setForeground(UITheme.TEXT_PRIMARY);
        itemCountLabel.setOpaque(true);
        itemCountLabel.setBackground(UITheme.SELECTED_BG);

        itemCountLabel.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 5, 10));

        filterBox.setFont(UITheme.SMALL_FONT);
        filterBox.setPreferredSize(new Dimension(180, 34));

        JLabel filterLabel = new JLabel("Show");
        filterLabel.setFont(UITheme.SMALL_FONT);
        filterLabel.setForeground(UITheme.TEXT_SECONDARY);
        filterLabel.setLabelFor(filterBox);

        JPanel controls = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        controls.setOpaque(false);
        controls.add(filterLabel);
        controls.add(filterBox);
        controls.add(itemCountLabel);

        heading.add(controls, BorderLayout.EAST);

        itemCountLabel.setToolTipText(
                "Purchase progress for the entire list.");

        copyButton.setToolTipText(
                "Copies the entire list, including hidden items.");
        card.add(heading, BorderLayout.NORTH);

        ingredientTable.setRowSorter(rowSorter);
        rowSorter.setSortsOnUpdates(false);

        for (int column = 0;
             column < tableModel.getColumnCount();
             column++) {

            rowSorter.setSortable(column, false);
        }

        ingredientTable.setFont(UITheme.BODY_FONT);
        ingredientTable.setForeground(UITheme.TEXT_PRIMARY);
        ingredientTable.setBackground(UITheme.CARD_BG);
        ingredientTable.setRowHeight(UITheme.TABLE_ROW_HEIGHT);

        ingredientTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        ingredientTable.setSelectionBackground(UITheme.SELECTED_BG);
        ingredientTable.setSelectionForeground(UITheme.TEXT_PRIMARY);
        ingredientTable.setShowVerticalLines(false);
        ingredientTable.setShowHorizontalLines(true);
        ingredientTable.setGridColor(UITheme.BORDER);
        ingredientTable.setIntercellSpacing(new Dimension(0, 1));
        ingredientTable.setFillsViewportHeight(true);

        ingredientTable.getTableHeader().setFont(
                UITheme.SMALL_FONT.deriveFont(Font.BOLD));
        ingredientTable.getTableHeader().setBackground(
                UITheme.SIDEBAR_BG);
        ingredientTable.getTableHeader().setForeground(
                UITheme.TEXT_PRIMARY);
        ingredientTable.getTableHeader().setReorderingAllowed(false);
        ingredientTable.getTableHeader().setPreferredSize(
                new Dimension(0, 44));

        ingredientTable.getColumnModel().getColumn(0)
                .setPreferredWidth(280);
        ingredientTable.getColumnModel().getColumn(1)
                .setPreferredWidth(160);
        ingredientTable.getColumnModel().getColumn(2)
                .setPreferredWidth(160);
        ingredientTable.getColumnModel().getColumn(3)
                .setPreferredWidth(180);
        ingredientTable.getColumnModel().getColumn(4)
                .setPreferredWidth(100);

        ingredientTable.getColumnModel().getColumn(4)
                .setMaxWidth(120);

        ingredientTable.setDefaultRenderer(
                Object.class,
                new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean selected,
                            boolean focused,
                            int row,
                            int column) {

                        super.getTableCellRendererComponent(
                                table,
                                value,
                                selected,
                                focused,
                                row,
                                column);

                        setBorder(BorderFactory.createEmptyBorder(
                                8, 12, 8, 12));

                        int modelRow = table.convertRowIndexToModel(row);

                        boolean requiresReview =
                                modelRow < viewModel.getRows().size()
                                        && viewModel.getRows()
                                        .get(modelRow)
                                        .requiresReview();

                        boolean purchased = Boolean.TRUE.equals(
                                table.getModel().getValueAt(modelRow, 4));

                        if (selected) {
                            setBackground(UITheme.SELECTED_BG);
                            setForeground(UITheme.TEXT_PRIMARY);
                        } else if (purchased) {
                            setBackground(UITheme.PAGE_BG);
                            setForeground(UITheme.TEXT_SECONDARY);
                        } else {
                            setBackground(UITheme.CARD_BG);
                            setForeground(
                                    requiresReview
                                            ? UITheme.WARNING
                                            : UITheme.TEXT_PRIMARY);
                        }

                        setFont(
                                column == 3
                                        ? UITheme.BODY_FONT.deriveFont(Font.BOLD)
                                        : UITheme.BODY_FONT);

                        setToolTipText(
                                value == null ? null : value.toString());

                        return this;
                    }
                });

        JScrollPane scroll = new JScrollPane(ingredientTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UITheme.CARD_BG);

        scroll.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        JPanel empty = new JPanel(new GridBagLayout());
        empty.setOpaque(false);

        JPanel emptyBody = new JPanel();
        emptyBody.setOpaque(false);
        emptyBody.setLayout(
                new BoxLayout(emptyBody, BoxLayout.Y_AXIS));

        JLabel icon = new JLabel(new AppIcon(
                AppIcon.Type.SHOPPING_CART,
                44,
                UITheme.PRIMARY));

        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        emptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyTitle.setFont(UITheme.SECTION_FONT);
        emptyTitle.setForeground(UITheme.TEXT_PRIMARY);

        emptyDescription.setAlignmentX(
                Component.CENTER_ALIGNMENT);
        emptyDescription.setFont(UITheme.SMALL_FONT);
        emptyDescription.setForeground(
                UITheme.TEXT_SECONDARY);

        emptyBody.add(icon);
        emptyBody.add(Box.createVerticalStrut(14));
        emptyBody.add(emptyTitle);
        emptyBody.add(Box.createVerticalStrut(8));
        emptyBody.add(emptyDescription);

        empty.add(emptyBody);

        resultContent.setOpaque(false);
        resultContent.add(scroll, "items");
        resultContent.add(empty, "empty");

        card.add(resultContent, BorderLayout.CENTER);

        statusArea.setEditable(false);
        statusArea.setLineWrap(true);
        statusArea.setWrapStyleWord(true);
        statusArea.setOpaque(false);
        statusArea.setFont(UITheme.SMALL_FONT);

        statusArea.setBorder(
                BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JScrollPane statusPane = new JScrollPane(statusArea);
        statusPane.setBorder(
                BorderFactory.createEmptyBorder());
        statusPane.setOpaque(false);
        statusPane.getViewport().setOpaque(false);

        JPanel footer = new JPanel(new BorderLayout(0, 10));
        footer.setOpaque(false);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0));
        actions.setOpaque(false);
        actions.add(confirmButton);
        actions.add(Box.createHorizontalStrut(10));
        actions.add(copyButton);

        footer.add(actions, BorderLayout.NORTH);
        footer.add(statusPane, BorderLayout.CENTER);

        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    public boolean selectRecipe(
            String recipeId,
            String recipeName) {

        if (!SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException(
                    "Select recipes from Swing's event dispatch thread.");
        }

        if (isBusy()) {
            return false;
        }

        if (recipeId == null || recipeId.isBlank()
                || recipeName == null || recipeName.isBlank()) {
            throw new IllegalArgumentException(
                    "Recipe ID and name are required.");
        }

        String id = recipeId.trim();
        String name = recipeName.trim();

        for (int i = 0; i < recipeBox.getItemCount(); i++) {
            RecipeOption existing = recipeBox.getItemAt(i);

            if (existing.id.equals(id)) {
                if (!existing.name.equals(name)) {
                    recipeBox.removeItemAt(i);
                    recipeBox.insertItemAt(
                            new RecipeOption(id, name), i);
                }

                recipeBox.setSelectedIndex(i);
                return true;
            }
        }

        RecipeOption option = new RecipeOption(id, name);
        recipeBox.addItem(option);
        recipeBox.setSelectedItem(option);

        return true;
    }

    private void showQuantityConfirmation(
            GenerateShoppingListController controller) {

        int selectedRow = ingredientTable.getSelectedRow();

        RecipeOption selectedRecipe =
                (RecipeOption) recipeBox.getSelectedItem();

        if (isBusy() || selectedRow < 0 || selectedRecipe == null) {
            return;
        }

        int modelRow =
                ingredientTable.convertRowIndexToModel(selectedRow);

        ShoppingListRow item =
                viewModel.getRows().get(modelRow);

        ShoppingQuantityDialog.show(this, item)
                .ifPresent(amount -> {
                    confirmedAmounts.put(
                            item.getIngredient(),
                            amount);

                    String recipeId = selectedRecipe.id;
                    Map<String, String> snapshot = Map.copyOf(confirmedAmounts);
                    viewModel.startLoading(true);
                    backgroundExecutor.execute(
                            () -> controller.confirmQuantity(recipeId, snapshot),
                            failure -> viewModel.setError(
                                    "Unable to generate the shopping list. Please try again."));
                });
    }

    private void copyShoppingList() {
        if (isBusy() || viewModel.getRecipeName().isEmpty()) {
            return;
        }

        if (ingredientTable.isEditing()) {
            if (!ingredientTable.getCellEditor().stopCellEditing()) {
                return;
            }
        }

        String newline = System.lineSeparator();

        StringBuilder text = new StringBuilder();
        text.append("Shopping list for ")
                .append(viewModel.getRecipeName())
                .append(newline)
                .append(newline);

        List<ShoppingListRow> rows = viewModel.getRows();

        if (rows.isEmpty()) {
            text.append("No additional ingredients needed.")
                    .append(newline);
        } else {
            for (int i = 0; i < rows.size(); i++) {
                ShoppingListRow row = rows.get(i);

                boolean purchased = Boolean.TRUE.equals(
                        tableModel.getValueAt(i, 4));

                text.append(purchased ? "[x] " : "[ ] ")
                        .append(row.getIngredient())
                        .append(" — To buy: ")
                        .append(row.getToBuy());

                if (row.requiresReview()) {
                    text.append(" [Needs confirmation]");
                }

                text.append(newline);
            }
        }

        try {
            Toolkit.getDefaultToolkit()
                    .getSystemClipboard()
                    .setContents(
                            new StringSelection(text.toString()),
                            null);

            copyButton.setText("Copied ✓");
            copyFeedbackTimer.restart();

        } catch (IllegalStateException | SecurityException exception) {
            copyFeedbackTimer.stop();
            copyButton.setText("Copy List");
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to copy the list. Please try again.",
                    "Copy List",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void applyListFilter() {
        int choice = filterBox.getSelectedIndex();

        if (choice == 0) {
            rowSorter.setRowFilter(null);
            return;
        }

        rowSorter.setRowFilter(
                new RowFilter<DefaultTableModel, Integer>() {

                    @Override
                    public boolean include(
                            Entry<? extends DefaultTableModel,
                                    ? extends Integer> entry) {

                        if (choice == 1) {
                            return !Boolean.TRUE.equals(
                                    entry.getValue(4));
                        }

                        int modelRow = entry.getIdentifier();

                        return modelRow >= 0
                                && modelRow < viewModel.getRows().size()
                                && viewModel.getRows()
                                .get(modelRow)
                                .requiresReview();
                    }
                });
    }

    private boolean isBusy() {
        return viewModel.isLoading()
                || searchViewModel.isLoading();
    }

    private void refreshControls() {
        boolean busy = isBusy();
        filterBox.setEnabled(!busy);
        changeRecipeButton.setEnabled(!busy);
        backToListButton.setEnabled(!busy);

        backToListButton.setVisible(
                !viewModel.getRecipeName().isEmpty());
        copyButton.setEnabled(
                !busy && !viewModel.getRecipeName().isEmpty());
        confirmButton.setEnabled(
                !busy
                        && recipeBox.getSelectedItem() != null
                        && ingredientTable.getSelectedRow() >= 0);

        queryField.setEnabled(!busy);
        searchButton.setEnabled(!busy);

        searchButton.setText(
                searchViewModel.isLoading()
                        ? "Searching..."
                        : "Search Recipes");

        recipeBox.setEnabled(
                !busy && recipeBox.getItemCount() > 0);

        generateButton.setEnabled(
                !busy && recipeBox.getSelectedItem() != null);

        generateButton.setText(
                viewModel.isLoading()
                        ? "Generating..."
                        : "Generate Shopping List");
    }

    private void refreshFromSearchViewModel() {
        recipeBox.removeAllItems();

        for (ShoppingSearchOption recipe
                : searchViewModel.getRecipes()) {

            recipeBox.addItem(
                    new RecipeOption(
                            recipe.getId(), recipe.getName()));
        }

        recipeBox.setSelectedIndex(-1);

        searchStatusLabel.setForeground(
                searchViewModel.getErrorMessage().isEmpty()
                        ? UITheme.TEXT_SECONDARY
                        : UITheme.ERROR);

        searchStatusLabel.setText(
                searchViewModel.getErrorMessage().isEmpty()
                        ? searchViewModel.getMessage()
                        : searchViewModel.getErrorMessage());

        refreshResultState();
        refreshControls();
    }

    private void refreshFromViewModel() {
        copyFeedbackTimer.stop();
        copyButton.setText("Copy List");
        tableModel.setRowCount(0);

        for (ShoppingListRow row : viewModel.getRows()) {
            tableModel.addRow(new Object[]{
                    row.getIngredient(),
                    row.getRequired(),
                    row.getAvailable(),
                    row.getToBuy(),
                    viewModel.isPurchased(row)
            });
        }

        applyListFilter();

        String name = viewModel.getRecipeName();
        if (!viewModel.isLoading()
                && viewModel.getErrorMessage().isEmpty()
                && !name.isEmpty()) {

            selectedRecipeLabel.setText(name);
            selectedRecipeLabel.setToolTipText(name);
            setSearchExpanded(false);

        } else if (!viewModel.getErrorMessage().isEmpty()) {
            setSearchExpanded(true);
        }

        resultLabel.setText(
                name.isEmpty()
                        ? "Shopping list"
                        : "Shopping list for " + name);

        resultLabel.setToolTipText(
                name.isEmpty() ? null : name);

        statusArea.setForeground(
                viewModel.getErrorMessage().isEmpty()
                        ? UITheme.TEXT_SECONDARY
                        : UITheme.ERROR);

        statusArea.setText(
                viewModel.getErrorMessage().isEmpty()
                        ? viewModel.getMessage()
                        : viewModel.getErrorMessage());

        refreshResultState();
        refreshControls();
    }

    private void refreshPurchaseProgress() {
        int total = tableModel.getRowCount();
        int purchased = 0;

        for (int row = 0; row < total; row++) {
            if (Boolean.TRUE.equals(
                    tableModel.getValueAt(row, 4))) {
                purchased++;
            }
        }

        itemCountLabel.setText(
                purchased + " / " + total + " purchased");

        ingredientTable.repaint();
    }

    private void refreshResultState() {
        int count = tableModel.getRowCount();

        refreshPurchaseProgress();

        if (count > 0) {
            if (ingredientTable.getRowCount() > 0) {
                resultLayout.show(resultContent, "items");
            } else {
                emptyTitle.setText(
                        filterBox.getSelectedIndex() == 1
                                ? "Everything is checked off"
                                : "No items need confirmation");

                emptyDescription.setText(
                        "Choose All to see the full shopping list.");

                resultLayout.show(resultContent, "empty");
            }

            return;
        }
        if (viewModel.isLoading()) {
            emptyTitle.setText("Checking your pantry");
            emptyDescription.setText(
                    "Your shopping list is being prepared.");

        } else if (searchViewModel.isLoading()) {
            emptyTitle.setText("Searching recipes");
            emptyDescription.setText(
                    "Your results will appear in the recipe selector above.");

        } else if (!viewModel.getErrorMessage().isEmpty()) {
            emptyTitle.setText("Let's try that again");
            emptyDescription.setText(
                    "Check the message below and generate a new list.");

        } else if (!viewModel.getRecipeName().isEmpty()) {
            emptyTitle.setText("You're ready to cook");
            emptyDescription.setText(
                    "Your pantry has all the required quantities.");

        } else {
            emptyTitle.setText("Plan your next shopping trip");
            emptyDescription.setText(
                    "Find a recipe, select it, and generate your shopping list.");
        }

        resultLayout.show(resultContent, "empty");
    }

    private static class IngredientRowRenderer extends JPanel
            implements ListCellRenderer<String> {

        private final JLabel text = new JLabel();

        private IngredientRowRenderer() {
            setLayout(new BorderLayout(14, 0));

            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(
                            0, 0, 1, 0, UITheme.BORDER),
                    BorderFactory.createEmptyBorder(
                            8, 12, 8, 12)));

            add(
                    new JLabel(new AppIcon(
                            AppIcon.Type.PACKAGE,
                            22,
                            UITheme.PRIMARY)),
                    BorderLayout.WEST);

            text.setFont(UITheme.BODY_FONT);
            text.setForeground(UITheme.TEXT_PRIMARY);

            add(text, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(
                JList<? extends String> list,
                String value,
                int index,
                boolean selected,
                boolean focused) {

            setBackground(
                    selected
                            ? UITheme.SELECTED_BG
                            : UITheme.CARD_BG);

            text.setText(value);
            text.setToolTipText(value);
            setToolTipText(value);

            return this;
        }
    }

    private static class RecipeOption {

        private final String id;
        private final String name;

        private RecipeOption(String id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
