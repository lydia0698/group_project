package view;

import entity.Recipe;
import entity.RecipeIngredient;
import entity.RecipeSummary;
import interface_adapter.search_recipes.SearchRecipesController;
import interface_adapter.search_recipes.SearchRecipesViewModel;

import javax.swing.*;
import java.awt.*;

public class SearchRecipesView extends JPanel {

    private final SearchRecipesViewModel viewModel;

    private final JComboBox<String> ingredientBox;
    private final DefaultListModel<RecipeSummary> recipeModel;
    private final JList<RecipeSummary> recipeList;
    private final JTextArea detailsArea;
    private final JLabel statusLabel;

    public SearchRecipesView(
            SearchRecipesController controller,
            SearchRecipesViewModel viewModel) {

        this.viewModel = viewModel;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15));

        JLabel title = new JLabel("Find Recipes");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        ingredientBox = new JComboBox<>();

        JButton refreshButton = new JButton("Refresh Pantry");
        JButton searchButton = new JButton("Search Recipes");

        JPanel controls = new JPanel(new BorderLayout(10, 0));
        controls.add(new JLabel("Available ingredient"),
                BorderLayout.WEST);
        controls.add(ingredientBox, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(refreshButton);
        buttons.add(searchButton);

        controls.add(buttons, BorderLayout.EAST);

        JPanel header = new JPanel(new BorderLayout(0, 15));
        header.add(title, BorderLayout.NORTH);
        header.add(controls, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);

        recipeModel = new DefaultListModel<>();
        recipeList = new JList<>(recipeModel);

        recipeList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        recipeList.setCellRenderer(
                new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(
                            JList<?> list, Object value,
                            int index, boolean isSelected,
                            boolean cellHasFocus) {

                        super.getListCellRendererComponent(
                                list, value, index,
                                isSelected, cellHasFocus);

                        if (value instanceof RecipeSummary recipe) {
                            setText(recipe.getName());
                        }

                        return this;
                    }
                });

        detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);

        JScrollPane resultsPane = new JScrollPane(recipeList);
        resultsPane.setBorder(
                BorderFactory.createTitledBorder("Matching Recipes"));

        JScrollPane detailsPane = new JScrollPane(detailsArea);
        detailsPane.setBorder(
                BorderFactory.createTitledBorder("Recipe Details"));

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                resultsPane,
                detailsPane);

        splitPane.setResizeWeight(0.35);

        add(splitPane, BorderLayout.CENTER);

        statusLabel = new JLabel(" ");
        add(statusLabel, BorderLayout.SOUTH);

        refreshButton.addActionListener(
                event -> controller.loadPantryIngredients());

        searchButton.addActionListener(event ->
                controller.searchByIngredient(
                        (String) ingredientBox.getSelectedItem()));

        recipeList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                RecipeSummary selected =
                        recipeList.getSelectedValue();

                if (selected != null) {
                    controller.selectRecipe(selected.getId());
                }
            }
        });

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

        boolean resultsChanged =
                recipeModel.size() != viewModel.getRecipes().size();

        if (!resultsChanged) {
            for (int i = 0; i < recipeModel.size(); i++) {
                if (recipeModel.get(i)
                        != viewModel.getRecipes().get(i)) {
                    resultsChanged = true;
                    break;
                }
            }
        }

        if (resultsChanged) {
            recipeModel.clear();

            for (RecipeSummary recipe : viewModel.getRecipes()) {
                recipeModel.addElement(recipe);
            }
        }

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