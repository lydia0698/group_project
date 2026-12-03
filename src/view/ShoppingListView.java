package view;

import entity.RecipeSummary;
import interface_adapter.generate_shopping_list.GenerateShoppingListController;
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

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "Ingredient",
                            "Required",
                            "In pantry",
                            "To buy"
                    },
                    0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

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

    public ShoppingListView(
            GenerateShoppingListController controller,
            GenerateShoppingListViewModel viewModel,
            SearchShoppingRecipesController searchController,
            SearchShoppingRecipesViewModel searchViewModel) {

        this.viewModel = viewModel;
        this.searchViewModel = searchViewModel;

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

        top.add(createSearchCard(), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(createResultsCard(), BorderLayout.CENTER);

        recipeBox.addActionListener(event -> {
            viewModel.setResult("", List.of(), "");
            refreshControls();
        });

        searchButton.addActionListener(event -> {
            if (!isBusy()) {
                viewModel.setResult("", List.of(), "");
                searchController.search(queryField.getText());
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
                controller.generate(selected.id);
            }
        });

        viewModel.addPropertyChangeListener(
                event -> refreshFromViewModel());

        searchViewModel.addPropertyChangeListener(
                event -> refreshFromSearchViewModel());

        refreshFromSearchViewModel();
        refreshFromViewModel();
    }

    private RoundedPanel createSearchCard() {
        RoundedPanel card = new RoundedPanel();
        card.setLayout(new BorderLayout(0, 12));

        card.setBorder(BorderFactory.createEmptyBorder(
                18, 20, 18, 20));

        JLabel heading = new JLabel("Choose a recipe");
        heading.setFont(UITheme.SECTION_FONT);
        heading.setForeground(UITheme.TEXT_PRIMARY);
        card.add(heading, BorderLayout.NORTH);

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

        heading.add(itemCountLabel, BorderLayout.EAST);
        card.add(heading, BorderLayout.NORTH);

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

                        if (selected) {
                            setBackground(UITheme.SELECTED_BG);
                            setForeground(UITheme.TEXT_PRIMARY);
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

        card.add(statusPane, BorderLayout.SOUTH);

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

    private boolean isBusy() {
        return viewModel.isLoading()
                || searchViewModel.isLoading();
    }

    private void refreshControls() {
        boolean busy = isBusy();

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

        for (RecipeSummary recipe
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
        tableModel.setRowCount(0);

        for (ShoppingListRow row : viewModel.getRows()) {
            tableModel.addRow(new Object[]{
                    row.getIngredient(),
                    row.getRequired(),
                    row.getAvailable(),
                    row.getToBuy()
            });
        }

        String name = viewModel.getRecipeName();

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

    private void refreshResultState() {
        int count = tableModel.getRowCount();

        itemCountLabel.setText(
                count == 1 ? "1 item" : count + " items");

        if (count > 0) {
            resultLayout.show(resultContent, "items");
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
