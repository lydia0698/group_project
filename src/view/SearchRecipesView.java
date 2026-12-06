
package view;

import interface_adapter.search_recipes.SearchRecipesController;
import interface_adapter.search_recipes.SearchRecipesViewModel;
import interface_adapter.search_recipes.SearchRecipesViewModel.RecipeSummaryDisplay;
import interface_adapter.search_recipes.SearchRecipesViewModel.RecipeDetailsDisplay;
import interface_adapter.search_recipes.SearchRecipesViewModel.RecipeIngredientDisplay;
import view.components.IngredientEmojiMapper;
import view.components.IngredientSelectionPanel;
import view.components.RoundedPanel;
import view.theme.UITheme;
import java.util.concurrent.ExecutionException;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SearchRecipesView extends JPanel {

    private final SearchRecipesViewModel viewModel;
    private final SearchRecipesController controller;

    private final JLabel selectionLabel =
            new JLabel("0 ingredients selected");

    private final IngredientSelectionPanel ingredientSelectionPanel =
            new IngredientSelectionPanel(count ->
                    selectionLabel.setText(
                            count + (count == 1
                                    ? " ingredient selected"
                                    : " ingredients selected")));

    private final JPanel recipeCardsPanel;

    private final CardLayout contentLayout = new CardLayout();
    private final JPanel mainContent =
            new JPanel(contentLayout);

    private final JTextArea detailsArea;

    private final JLabel detailTitle = new JLabel();
    private final JLabel ingredientCount = new JLabel();

    private final JPanel detailImageHost =
            new JPanel(new BorderLayout());

    private final JPanel ingredientRows = new JPanel();

    private String displayedDetailId;
    private boolean searchInProgress = false;
    private final JLabel statusLabel;
    private final JLabel resultsLabel;

    private List<RecipeSummaryDisplay> displayedRecipes =
            new ArrayList<>();

    public SearchRecipesView(
            SearchRecipesController controller,
            SearchRecipesViewModel viewModel) {

        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(0xF8F9F5));

        setBorder(BorderFactory.createEmptyBorder(
                30, 35, 30, 35));

        // Page title

        JLabel title = new JLabel("Find Recipes");
        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setForeground(new Color(0x244B3B));

        JLabel subtitle = new JLabel(
                "Discover delicious meals with ingredients you already have.");

        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(0x65766A));

        JPanel titlePanel = new JPanel();

        titlePanel.setLayout(
                new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(8));
        titlePanel.add(subtitle);

        // Search controls

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBackground(new Color(0xEDF1E9));
        refreshButton.setForeground(new Color(0x244B3B));
        refreshButton.setPreferredSize(
                new Dimension(100, 42));

        JButton searchButton = new JButton("Search Recipes");
        searchButton.setBackground(new Color(0x47775B));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFont(new Font("Arial", Font.BOLD, 14));
        searchButton.setPreferredSize(
                new Dimension(160, 42));

        JButton clearButton = new JButton("Clear");
        clearButton.setBackground(UITheme.SIDEBAR_BG);
        clearButton.setForeground(UITheme.TEXT_PRIMARY);

        clearButton.setPreferredSize(
                new Dimension(80, 42));

        clearButton.addActionListener(event ->
                ingredientSelectionPanel.clearSelection());

        JLabel searchTitle =
                new JLabel("What's in your pantry?");

        searchTitle.setFont(new Font("Arial", Font.BOLD, 18));
        searchTitle.setForeground(new Color(0x244B3B));

        JLabel ingredientLabel = new JLabel(
                "Select one or more ingredients.");

        ingredientLabel.setFont(
                new Font("Arial", Font.PLAIN, 13));

        ingredientLabel.setForeground(new Color(0x65766A));

        JPanel searchLabels = new JPanel();

        searchLabels.setLayout(
                new BoxLayout(searchLabels, BoxLayout.Y_AXIS));

        searchLabels.setOpaque(false);
        searchLabels.add(searchTitle);
        searchLabels.add(Box.createVerticalStrut(8));
        searchLabels.add(ingredientLabel);

        JPanel searchRow =
                new JPanel(new BorderLayout(12, 0));

        searchRow.setOpaque(false);

        searchRow.add(
                ingredientSelectionPanel, BorderLayout.CENTER);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));

        buttons.setOpaque(false);
        buttons.add(clearButton);
        buttons.add(refreshButton);
        buttons.add(searchButton);

        selectionLabel.setFont(UITheme.SMALL_FONT);
        selectionLabel.setForeground(UITheme.TEXT_SECONDARY);

        JPanel searchFooter = new JPanel(new BorderLayout());

        searchFooter.setOpaque(false);
        searchFooter.add(selectionLabel, BorderLayout.WEST);
        searchFooter.add(buttons, BorderLayout.EAST);

        searchRow.add(searchFooter, BorderLayout.SOUTH);

        JPanel controls =
                new JPanel(new BorderLayout(0, 15));

        controls.setBackground(Color.WHITE);

        controls.setBorder(BorderFactory.createCompoundBorder(
                new com.formdev.flatlaf.ui.FlatLineBorder(
                        new Insets(0, 0, 0, 0),
                        new Color(0xDCE5DB), 1, 20),
                BorderFactory.createEmptyBorder(
                        20, 24, 20, 24)));

        controls.add(searchLabels, BorderLayout.NORTH);
        controls.add(searchRow, BorderLayout.CENTER);

        JPanel header =
                new JPanel(new BorderLayout(0, 15));

        header.setOpaque(false);
        header.add(titlePanel, BorderLayout.NORTH);
        header.add(controls, BorderLayout.CENTER);

        // Recipe results

        resultsLabel = new JLabel("Matching Recipes");

        resultsLabel.setFont(
                new Font("Arial", Font.BOLD, 20));

        resultsLabel.setForeground(new Color(0x244B3B));

        recipeCardsPanel =
                new JPanel(new GridLayout(0, 3, 16, 16));

        recipeCardsPanel.setBackground(new Color(0xF8F9F5));

        JPanel cardsWrapper =
                new JPanel(new BorderLayout());

        cardsWrapper.setOpaque(false);
        cardsWrapper.add(
                recipeCardsPanel, BorderLayout.NORTH);

        JScrollPane resultsPane =
                new JScrollPane(cardsWrapper);

        resultsPane.setBorder(
                BorderFactory.createEmptyBorder());

        resultsPane.getViewport()
                .setBackground(new Color(0xF8F9F5));

        resultsPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        JPanel resultsSection =
                new JPanel(new BorderLayout(0, 15));

        resultsSection.setOpaque(false);

        resultsSection.add(
                resultsLabel, BorderLayout.NORTH);

        resultsSection.add(
                resultsPane, BorderLayout.CENTER);

        resultsSection.setPreferredSize(
                new Dimension(520, 400));

        // Recipe hero card

        RoundedPanel hero = new RoundedPanel();

        hero.setLayout(new BorderLayout(24, 0));

        hero.setBorder(BorderFactory.createEmptyBorder(
                18, 18, 18, 24));

        detailImageHost.setOpaque(false);

        detailImageHost.setPreferredSize(
                new Dimension(180, 180));

        hero.add(detailImageHost, BorderLayout.WEST);

        JPanel heroText = new JPanel();

        heroText.setOpaque(false);

        heroText.setLayout(
                new BoxLayout(heroText, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("RECIPE DETAILS");

        eyebrow.setFont(UITheme.SMALL_FONT);
        eyebrow.setForeground(UITheme.TEXT_SECONDARY);

        detailTitle.setFont(UITheme.TITLE_FONT);
        detailTitle.setForeground(UITheme.TEXT_PRIMARY);

        ingredientCount.setFont(UITheme.BODY_FONT);
        ingredientCount.setForeground(UITheme.TEXT_SECONDARY);

        heroText.add(Box.createVerticalGlue());
        heroText.add(eyebrow);
        heroText.add(Box.createVerticalStrut(12));
        heroText.add(detailTitle);
        heroText.add(Box.createVerticalStrut(12));
        heroText.add(ingredientCount);
        heroText.add(Box.createVerticalGlue());

        hero.add(heroText, BorderLayout.CENTER);

        // Ingredients card

        ingredientRows.setOpaque(false);

        ingredientRows.setLayout(
                new BoxLayout(ingredientRows, BoxLayout.Y_AXIS));

        JScrollPane ingredientScroll =
                new JScrollPane(ingredientRows);

        ingredientScroll.setBorder(null);

        ingredientScroll.getViewport()
                .setBackground(UITheme.CARD_BG);

        ingredientScroll.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        ingredientScroll.getVerticalScrollBar()
                .setUnitIncrement(16);

        RoundedPanel ingredientsCard =
                createDetailCard("Ingredients");

        ingredientsCard.add(
                ingredientScroll, BorderLayout.CENTER);

        // Instructions card

        detailsArea = new JTextArea();

        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setFont(UITheme.BODY_FONT);
        detailsArea.setForeground(UITheme.TEXT_PRIMARY);
        detailsArea.setBackground(UITheme.CARD_BG);

        detailsArea.setMargin(new Insets(8, 4, 12, 8));

        JScrollPane detailsPane =
                new JScrollPane(detailsArea);

        detailsPane.setBorder(null);

        detailsPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        RoundedPanel instructionsCard =
                createDetailCard("Cooking Instructions");

        instructionsCard.add(
                detailsPane, BorderLayout.CENTER);

        JPanel detailColumns =
                new JPanel(new GridLayout(1, 2, 16, 0));

        detailColumns.setOpaque(false);
        detailColumns.add(ingredientsCard);
        detailColumns.add(instructionsCard);

        JPanel detailsSection =
                new JPanel(new BorderLayout(0, 16));

        detailsSection.setOpaque(false);
        detailsSection.add(hero, BorderLayout.NORTH);
        detailsSection.add(detailColumns, BorderLayout.CENTER);

        // Main content

        JButton backButton =
                new JButton("← Back to Recipes");

        backButton.setFont(UITheme.BUTTON_FONT);
        backButton.setBackground(UITheme.SIDEBAR_BG);
        backButton.setForeground(UITheme.TEXT_PRIMARY);

        backButton.addActionListener(e ->
                contentLayout.show(mainContent, "results"));

        JPanel detailPage =
                new JPanel(new BorderLayout(0, 16));

        detailPage.setOpaque(false);

        backButton.setPreferredSize(
                new Dimension(180, 38));

        backButton.putClientProperty(
                "JButton.buttonType", "roundRect");

        JPanel backBar = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0));

        backBar.setOpaque(false);
        backBar.add(backButton);

        detailPage.add(backBar, BorderLayout.NORTH);
        detailPage.add(detailsSection, BorderLayout.CENTER);

        mainContent.setOpaque(false);

        JPanel resultsPage =
                new JPanel(new BorderLayout(0, 20));

        resultsPage.setOpaque(false);
        resultsPage.add(header, BorderLayout.NORTH);
        resultsPage.add(resultsSection, BorderLayout.CENTER);

        mainContent.add(resultsPage, "results");
        mainContent.add(detailPage, "details");

        add(mainContent, BorderLayout.CENTER);

        statusLabel = new JLabel(" ");
        add(statusLabel, BorderLayout.SOUTH);

        // Event listeners

        refreshButton.addActionListener(
                event -> controller.loadPantryIngredients());


        searchButton.addActionListener(event -> {

            if (searchInProgress) {
                return;
            }

            List<String> selected =
                    ingredientSelectionPanel.getSelectedIngredients();

            if (selected.isEmpty()) {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText(
                        "Please select at least one ingredient.");
                return;
            }

            searchInProgress = true;

            searchButton.setEnabled(false);
            refreshButton.setEnabled(false);
            clearButton.setEnabled(false);

            searchButton.setText("Searching...");

            statusLabel.setForeground(UITheme.TEXT_SECONDARY);
            statusLabel.setText("Searching and ranking recipes...");

            contentLayout.show(mainContent, "results");

            SwingWorker<Void, Void> worker =
                    new SwingWorker<>() {

                        @Override
                        protected Void doInBackground() {

                            controller.searchByIngredients(selected);

                            return null;
                        }

                        @Override
                        protected void done() {

                            try {
                                get();

                            } catch (InterruptedException e) {

                                Thread.currentThread().interrupt();

                                statusLabel.setForeground(Color.RED);
                                statusLabel.setText("Search interrupted.");

                            } catch (ExecutionException e) {

                                statusLabel.setForeground(Color.RED);
                                statusLabel.setText("Unable to search for recipes.");

                            } finally {

                                searchInProgress = false;

                                searchButton.setEnabled(true);
                                refreshButton.setEnabled(true);
                                clearButton.setEnabled(true);

                                searchButton.setText("Search Recipes");
                            }
                        }
                    };

            worker.execute();
        });

        viewModel.addPropertyChangeListener(
                event -> refreshFromViewModel());

        controller.loadPantryIngredients();
    }

    private void refreshFromViewModel() {

        ingredientSelectionPanel.setIngredients(
                viewModel.getPantryIngredients());

        // Rebuild cards only when results change

        List<RecipeSummaryDisplay> recipes = viewModel.getRecipes();

        if (!displayedRecipes.equals(recipes)) {

            displayedRecipes = new ArrayList<>(recipes);

            recipeCardsPanel.removeAll();

            for (RecipeSummaryDisplay summary : recipes) {

                RecipeCard card = new RecipeCard(
                        summary,
                        () -> {

                            if (searchInProgress) {
                                return;
                            }

                            renderRecipeDetails(null);

                            contentLayout.show(
                                    mainContent, "details");

                            controller.selectRecipe(
                                    summary.id());
                        });

                recipeCardsPanel.add(card);
            }

            recipeCardsPanel.revalidate();
            recipeCardsPanel.repaint();
        }

        resultsLabel.setText(
                "Matching Recipes (" + recipes.size() + ")");

        renderRecipeDetails(viewModel.getSelectedRecipe());

        statusLabel.setForeground(Color.RED);
        statusLabel.setText(viewModel.getErrorMessage());
    }

    private RoundedPanel createDetailCard(String title) {

        RoundedPanel card = new RoundedPanel();

        card.setLayout(new BorderLayout(0, 16));

        card.setBorder(BorderFactory.createEmptyBorder(
                20, 20, 20, 20));

        JLabel heading = new JLabel(title);

        heading.setFont(UITheme.SECTION_FONT);
        heading.setForeground(UITheme.TEXT_PRIMARY);

        card.add(heading, BorderLayout.NORTH);

        return card;
    }

    private void renderRecipeDetails(RecipeDetailsDisplay recipe) {

        if (recipe == null) {

            displayedDetailId = null;

            detailTitle.setText("Recipe Details");
            ingredientCount.setText("");
            detailsArea.setText("");

            detailImageHost.removeAll();
            ingredientRows.removeAll();

            detailImageHost.revalidate();
            detailImageHost.repaint();

            ingredientRows.revalidate();
            ingredientRows.repaint();

            return;
        }

        if (recipe.id().equals(displayedDetailId)) {
            return;
        }

        displayedDetailId = recipe.id();

        detailTitle.setText(recipe.name());

        ingredientCount.setText(
                recipe.ingredients().size()
                        + " ingredients");

        // Reuse the image from the matching search result

        detailImageHost.removeAll();

        JLabel image = new JLabel();

        image.setHorizontalAlignment(SwingConstants.CENTER);
        image.setOpaque(true);
        image.setBackground(UITheme.SIDEBAR_BG);
        image.setForeground(UITheme.TEXT_SECONDARY);

        String imageUrl = null;

        for (RecipeSummaryDisplay summary : displayedRecipes) {

            if (summary.id().equals(recipe.id())) {
                imageUrl = summary.imageUrl();
                break;
            }
        }

        detailImageHost.add(image, BorderLayout.CENTER);

        RecipeImageLoader.loadImage(
                imageUrl, image, 180, 180);

        // Ingredient list

        ingredientRows.removeAll();

        for (RecipeIngredientDisplay ingredient
                : recipe.ingredients()) {

            JPanel row =
                    new JPanel(new BorderLayout(12, 0));

            row.setOpaque(false);

            row.setBorder(BorderFactory.createEmptyBorder(
                    10, 4, 10, 4));

            row.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 48));

            row.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel emoji = new JLabel(
                    IngredientEmojiMapper.emojiFor(
                            ingredient.name()));

            emoji.setFont(new Font(
                    "Apple Color Emoji", Font.PLAIN, 22));

            emoji.setPreferredSize(
                    new Dimension(32, 28));

            JLabel name = new JLabel(ingredient.name());

            name.setFont(UITheme.BODY_FONT);
            name.setForeground(UITheme.TEXT_PRIMARY);
            name.setToolTipText(ingredient.name());

            JLabel amount = new JLabel(
                    ingredient.recipeAmount());

            amount.setFont(UITheme.SMALL_FONT);
            amount.setForeground(UITheme.TEXT_SECONDARY);

            row.add(emoji, BorderLayout.WEST);
            row.add(name, BorderLayout.CENTER);
            row.add(amount, BorderLayout.EAST);

            ingredientRows.add(row);

            JSeparator separator = new JSeparator();

            separator.setForeground(UITheme.BORDER);

            separator.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 1));

            ingredientRows.add(separator);
        }

        // Cooking instructions

        detailsArea.setText(recipe.instructions());
        detailsArea.setCaretPosition(0);

        detailImageHost.revalidate();
        detailImageHost.repaint();

        ingredientRows.revalidate();
        ingredientRows.repaint();
    }
}
