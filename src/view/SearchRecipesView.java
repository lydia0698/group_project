package view;

import entity.Recipe;
import entity.RecipeIngredient;
import entity.RecipeSummary;
import interface_adapter.search_recipes.SearchRecipesController;
import interface_adapter.search_recipes.SearchRecipesViewModel;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SearchRecipesView extends JPanel {

    private final SearchRecipesViewModel viewModel;
    private final SearchRecipesController controller;

    private final JComboBox<String> ingredientBox;
    private final JPanel recipeCardsPanel;
    private final JTextArea detailsArea;
    private final JLabel statusLabel;
    private final JLabel resultsLabel;

    private List<RecipeSummary> displayedRecipes = new ArrayList<>();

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

        ingredientBox = new JComboBox<>();
        ingredientBox.setFont(new Font("Arial", Font.PLAIN, 14));
        ingredientBox.setPreferredSize(new Dimension(200, 42));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBackground(new Color(0xEDF1E9));
        refreshButton.setForeground(new Color(0x244B3B));
        refreshButton.setPreferredSize(new Dimension(100, 42));

        JButton searchButton = new JButton("Search Recipes");
        searchButton.setBackground(new Color(0x47775B));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFont(new Font("Arial", Font.BOLD, 14));
        searchButton.setPreferredSize(new Dimension(160, 42));

        JLabel searchTitle = new JLabel("What's in your pantry?");
        searchTitle.setFont(new Font("Arial", Font.BOLD, 18));
        searchTitle.setForeground(new Color(0x244B3B));

        JLabel ingredientLabel = new JLabel(
                "Select an available ingredient");
        ingredientLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        ingredientLabel.setForeground(new Color(0x65766A));

        JPanel searchLabels = new JPanel();
        searchLabels.setLayout(
                new BoxLayout(searchLabels, BoxLayout.Y_AXIS));
        searchLabels.setOpaque(false);
        searchLabels.add(searchTitle);
        searchLabels.add(Box.createVerticalStrut(8));
        searchLabels.add(ingredientLabel);

        JPanel searchRow = new JPanel(new BorderLayout(12, 0));
        searchRow.setOpaque(false);
        searchRow.add(ingredientBox, BorderLayout.CENTER);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(refreshButton);
        buttons.add(searchButton);

        searchRow.add(buttons, BorderLayout.EAST);

        JPanel controls = new JPanel(new BorderLayout(0, 15));
        controls.setBackground(Color.WHITE);
        controls.setBorder(BorderFactory.createCompoundBorder(
                new com.formdev.flatlaf.ui.FlatLineBorder(
                        new Insets(0, 0, 0, 0),
                        new Color(0xDCE5DB), 1, 20),
                BorderFactory.createEmptyBorder(20, 24, 20, 24)));

        controls.add(searchLabels, BorderLayout.NORTH);
        controls.add(searchRow, BorderLayout.CENTER);

        JPanel header = new JPanel(new BorderLayout(0, 15));
        header.setOpaque(false);
        header.add(titlePanel, BorderLayout.NORTH);
        header.add(controls, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);

        // Recipe results

        resultsLabel = new JLabel("Matching Recipes");
        resultsLabel.setFont(new Font("Arial", Font.BOLD, 20));
        resultsLabel.setForeground(new Color(0x244B3B));

        recipeCardsPanel = new JPanel(new GridLayout(0, 2, 16, 16));
        recipeCardsPanel.setBackground(new Color(0xF8F9F5));

        JPanel cardsWrapper = new JPanel(new BorderLayout());
        cardsWrapper.setOpaque(false);
        cardsWrapper.add(recipeCardsPanel, BorderLayout.NORTH);

        JScrollPane resultsPane = new JScrollPane(cardsWrapper);
        resultsPane.setBorder(BorderFactory.createEmptyBorder());
        resultsPane.getViewport().setBackground(new Color(0xF8F9F5));
        resultsPane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel resultsSection = new JPanel(new BorderLayout(0, 15));
        resultsSection.setOpaque(false);
        resultsSection.add(resultsLabel, BorderLayout.NORTH);
        resultsSection.add(resultsPane, BorderLayout.CENTER);
        resultsSection.setPreferredSize(new Dimension(520, 400));

        // Recipe details

        JLabel detailsTitle = new JLabel("Recipe Details");
        detailsTitle.setFont(new Font("Arial", Font.BOLD, 20));
        detailsTitle.setForeground(new Color(0x244B3B));

        detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setFont(new Font("Arial", Font.PLAIN, 14));
        detailsArea.setForeground(new Color(0x244B3B));
        detailsArea.setBackground(Color.WHITE);
        detailsArea.setMargin(new Insets(15, 15, 15, 15));

        JScrollPane detailsPane = new JScrollPane(detailsArea);
        detailsPane.setBorder(BorderFactory.createEmptyBorder());

        JPanel detailsSection = new JPanel(new BorderLayout(0, 15));
        detailsSection.setOpaque(false);
        detailsSection.add(detailsTitle, BorderLayout.NORTH);
        detailsSection.add(detailsPane, BorderLayout.CENTER);
        detailsSection.setPreferredSize(new Dimension(300, 400));

        // Main content

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                resultsSection,
                detailsSection);

        splitPane.setResizeWeight(0.65);
        splitPane.setDividerSize(12);
        splitPane.setBorder(BorderFactory.createEmptyBorder());

        add(splitPane, BorderLayout.CENTER);

        statusLabel = new JLabel(" ");
        add(statusLabel, BorderLayout.SOUTH);

        // Event listeners

        refreshButton.addActionListener(
                event -> controller.loadPantryIngredients());

        searchButton.addActionListener(event ->
                controller.searchByIngredient(
                        (String) ingredientBox.getSelectedItem()));

        viewModel.addPropertyChangeListener(
                event -> refreshFromViewModel());

        controller.loadPantryIngredients();
    }

    private void refreshFromViewModel() {

        String selectedIngredient =
                (String) ingredientBox.getSelectedItem();

        ingredientBox.removeAllItems();

        for (String ingredient : viewModel.getPantryIngredients()) {
            ingredientBox.addItem(ingredient);
        }

        if (selectedIngredient != null
                && viewModel.getPantryIngredients()
                .contains(selectedIngredient)) {

            ingredientBox.setSelectedItem(selectedIngredient);
        }

        // Rebuild cards only when results change

        List<RecipeSummary> recipes = viewModel.getRecipes();

        if (!displayedRecipes.equals(recipes)) {

            displayedRecipes = new ArrayList<>(recipes);

            recipeCardsPanel.removeAll();

            for (RecipeSummary summary : recipes) {

                RecipeCard card = new RecipeCard(
                        summary,
                        () -> {
                            detailsArea.setText("");
                            controller.selectRecipe(summary.getId());
                        });

                recipeCardsPanel.add(card);
            }

            recipeCardsPanel.revalidate();
            recipeCardsPanel.repaint();
        }

        resultsLabel.setText(
                "Matching Recipes (" + recipes.size() + ")");

        // Update selected recipe details

        Recipe recipe = viewModel.getSelectedRecipe();

        if (recipe == null) {

            detailsArea.setText("");

        } else {

            StringBuilder details = new StringBuilder();

            details.append(recipe.getName())
                    .append("\n\nIngredients:\n");

            for (RecipeIngredient ingredient : recipe.getIngredients()) {

                details.append("- ")
                        .append(ingredient.getName())
                        .append(" — ")
                        .append(ingredient.getRecipeAmount())
                        .append("\n");
            }

            details.append("\nCooking Instructions:\n")
                    .append(recipe.getInstructions());

            detailsArea.setText(details.toString());
            detailsArea.setCaretPosition(0);
        }

        statusLabel.setForeground(Color.RED);
        statusLabel.setText(viewModel.getErrorMessage());
    }
}