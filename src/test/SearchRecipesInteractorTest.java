package test;

import entity.PantryItem;
import entity.Recipe;
import entity.RecipeIngredient;
import entity.RecipeSummary;
import use_case.pantry.PantryRepository;
import use_case.search_recipes.*;

import java.math.BigDecimal;
import java.util.List;

public class SearchRecipesInteractorTest {

    public static void main(String[] args) {

        PantryRepository pantryRepository = new PantryRepository() {

            @Override
            public List<PantryItem> findAll() {
                return List.of(
                        new PantryItem("1", "Chicken",
                                BigDecimal.ONE, "g", null),
                        new PantryItem("2", "Tomato",
                                BigDecimal.ONE, "g", null)
                );
            }

            @Override
            public PantryItem findById(String id) {
                return null;
            }

            @Override
            public void save(PantryItem item) {
            }

            @Override
            public void deleteById(String id) {
            }
        };

        TestPresenter presenter = new TestPresenter();

        SearchRecipesInteractor interactor =
                new SearchRecipesInteractor(
                        pantryRepository,

                        ingredient -> ingredient.equals("Chicken")
                                ? List.of(new RecipeSummary(
                                "123", "Chicken Curry"))
                                : List.of(),

                        id -> id.equals("123")
                                ? new Recipe(
                                "123",
                                "Chicken Curry",
                                List.of(new RecipeIngredient(
                                        "Chicken", "500g")),
                                "Cook the chicken.")
                                : null,

                        presenter
                );

        // Test 1: Load pantry ingredients
        interactor.loadPantryIngredients();

        check(presenter.output.getPantryIngredients()
                        .equals(List.of("Chicken", "Tomato")),
                "load pantry ingredients");

        // Test 2: Search recipes
        interactor.searchByIngredients(new SearchRecipesInputData(List.of("Chicken")));

        check(presenter.output.getRecipes().size() == 1
                        && presenter.output.getRecipes().get(0)
                        .name().equals("Chicken Curry"),
                "search recipes");

        // Test 3: Select recipe
        interactor.selectRecipe(new SelectRecipeInputData("123"));

        check(presenter.output.getSelectedRecipe()
                        .instructions().equals("Cook the chicken."),
                "select recipe");

        // Test 4: No matching recipes
        interactor.searchByIngredients(new SearchRecipesInputData(List.of("Unknown")));

        check(presenter.output.getRecipes().isEmpty(),
                "no matching recipes");

        // Test 5: Empty ingredient
        interactor.searchByIngredients(new SearchRecipesInputData(List.of()));

        check("Please select an ingredient."
                        .equals(presenter.error),
                "empty ingredient");

        interactor.searchByIngredients(
                new SearchRecipesInputData(List.of("")));

        check("Invalid ingredient.".equals(presenter.error),
                "invalid ingredient");

        // Test 6: Recipe not found
        interactor.selectRecipe(new SelectRecipeInputData("999"));

        check("Recipe not found.".equals(presenter.error),
                "recipe not found");
    }

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("FAIL: " + name);
        }

        System.out.println("PASS: " + name);
    }

    private static class TestPresenter
            implements SearchRecipesOutputBoundary {

        private SearchRecipesOutputData output;
        private String error;

        @Override
        public void presentPantryIngredients(
                SearchRecipesOutputData outputData) {
            output = outputData;
        }

        @Override
        public void presentSearchResults(
                SearchRecipesOutputData outputData) {
            output = outputData;
        }

        @Override
        public void presentRecipeDetails(
                SearchRecipesOutputData outputData) {
            output = outputData;
        }

        @Override
        public void presentError(String message) {
            error = message;
        }
    }
}