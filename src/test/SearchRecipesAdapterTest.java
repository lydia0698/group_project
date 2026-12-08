package test;

import interface_adapter.search_recipes.*;
import use_case.search_recipes.*;

import java.util.List;

public class SearchRecipesAdapterTest {

    public static void main(String[] args) {

        SearchRecipesViewModel viewModel =
                new SearchRecipesViewModel();

        SearchRecipesPresenter presenter =
                new SearchRecipesPresenter(
                        viewModel,
                        new interface_adapter.common.UiExecutor() {
                            public boolean isUiThread() {
                                return true;
                            }

                            public void execute(Runnable action) {
                                action.run();
                            }
                        });

        int[] notifications = {0};

        viewModel.addPropertyChangeListener(
                event -> notifications[0]++);

        SearchRecipesInputBoundary interactor =
                new SearchRecipesInputBoundary() {

                    @Override
                    public void loadPantryIngredients() {
                        presenter.presentPantryIngredients(
                                new SearchRecipesOutputData(
                                        List.of("Chicken", "Tomato"),
                                        List.of(), null));
                    }

                    @Override
                    public void searchByIngredients(
                            SearchRecipesInputData inputData) {

                        List<String> ingredients =
                                inputData.ingredients();

                        boolean matches =
                                ingredients.equals(List.of("Chicken"))
                                || (ingredients.contains("Chicken")
                                && ingredients.contains("Tomato"));

                        presenter.presentSearchResults(
                                new SearchRecipesOutputData(
                                        List.of(),
                                        matches
                                                ? List.of(new RecipeSummaryOutputData(
                                                "123", "Chicken Curry", ""))
                                                : List.of(),
                                        null));
                    }

                    @Override
                    public void selectRecipe(SelectRecipeInputData inputData) {
                        String recipeId = inputData.recipeId();
                        if (recipeId.equals("123")) {
                            presenter.presentRecipeDetails(
                                    new SearchRecipesOutputData(
                                            List.of(), List.of(),
                                            new RecipeDetailsOutputData(
                                                    "123",
                                                    "Chicken Curry",
                                                    List.of(),
                                                    "Cook the chicken.")));
                        } else {
                            presenter.presentError("Recipe not found.");
                        }
                    }
                };

        SearchRecipesController controller =
                new SearchRecipesController(interactor);

        // Test 1: Load pantry ingredients
        controller.loadPantryIngredients();

        check(viewModel.getPantryIngredients()
                        .equals(List.of("Chicken", "Tomato")),
                "load pantry ingredients");

        // Test 2: Search recipes
        controller.searchByIngredient("Chicken");

        check(viewModel.getRecipes().size() == 1
                        && viewModel.getRecipes().get(0)
                        .name().equals("Chicken Curry"),
                "search results");

        // Test 3: Select recipe
        controller.selectRecipe("123");

        check(viewModel.getSelectedRecipe() != null
                        && viewModel.getSelectedRecipe()
                        .instructions().equals("Cook the chicken."),
                "recipe details");

        // Test 4: No matching recipes
        controller.searchByIngredient("Unknown");

        check(viewModel.getRecipes().isEmpty()
                        && viewModel.getSelectedRecipe() == null
                        && viewModel.getErrorMessage()
                        .equals("No matching recipes found."),
                "no matching recipes");

        // Test 5: Error handling
        controller.selectRecipe("999");

        check(viewModel.getErrorMessage()
                        .equals("Recipe not found."),
                "error handling");

        // Test 6: Clear previous error
        controller.searchByIngredient("Chicken");

        check(viewModel.getErrorMessage().isEmpty(),
                "clear previous error");

        // Test 7: Observer notifications
        check(notifications[0] == 6,
                "property change notifications");

        // Test 8: Clear stale recipe details after failed selection
        controller.selectRecipe("123");

        check(viewModel.getSelectedRecipe() != null,
                "successful recipe selection before failure");

        controller.selectRecipe("999");

        check(viewModel.getSelectedRecipe() == null
                        && viewModel.getErrorMessage()
                        .equals("Recipe not found."),
                "clear stale recipe details after failed selection");
    }

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("FAIL: " + name);
        }

        System.out.println("PASS: " + name);
    }
}
