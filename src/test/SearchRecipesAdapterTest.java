package test;

import entity.Recipe;
import entity.RecipeSummary;
import interface_adapter.search_recipes.*;
import use_case.search_recipes.*;

import java.util.List;

public class SearchRecipesAdapterTest {

    public static void main(String[] args) {

        SearchRecipesViewModel viewModel =
                new SearchRecipesViewModel();

        SearchRecipesPresenter presenter =
                new SearchRecipesPresenter(viewModel);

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
                    public void searchByIngredient(String ingredient) {
                        presenter.presentSearchResults(
                                new SearchRecipesOutputData(
                                        List.of(),
                                        ingredient.equals("Chicken")
                                                ? List.of(new RecipeSummary(
                                                "123", "Chicken Curry"))
                                                : List.of(),
                                        null));
                    }

                    @Override
                    public void searchByIngredients(List<String> ingredients) {
                        presenter.presentSearchResults(
                                new SearchRecipesOutputData(
                                        List.of(),
                                        ingredients.contains("Chicken")
                                                && ingredients.contains("Tomato")
                                                ? List.of(new RecipeSummary(
                                                "123", "Chicken Curry"))
                                                : List.of(),
                                        null));
                    }

                    @Override
                    public void selectRecipe(String recipeId) {
                        if (recipeId.equals("123")) {
                            presenter.presentRecipeDetails(
                                    new SearchRecipesOutputData(
                                            List.of(), List.of(),
                                            new Recipe(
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
                        .getName().equals("Chicken Curry"),
                "search results");

        // Test 3: Select recipe
        controller.selectRecipe("123");

        check(viewModel.getSelectedRecipe() != null
                        && viewModel.getSelectedRecipe()
                        .getInstructions().equals("Cook the chicken."),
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