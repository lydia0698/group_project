
package test;

import entity.PantryItem;
import entity.Recipe;
import entity.RecipeIngredient;
import entity.RecipeSummary;
import use_case.pantry.PantryRepository;
import use_case.search_recipes.*;

import java.math.BigDecimal;
import java.util.List;

public class MultiIngredientSearchTest {

    public static void main(String[] args) {

        List<PantryItem> pantryItems = List.of(
                new PantryItem("1", "Chicken",
                        BigDecimal.ONE, "g", null),
                new PantryItem("2", "Egg",
                        BigDecimal.ONE, "g", null),
                new PantryItem("3", "Tomato",
                        BigDecimal.ONE, "g", null),
                new PantryItem("4", "Salt",
                        BigDecimal.ZERO, "g", null)
        );

        PantryRepository repository = new PantryRepository() {

            @Override
            public List<PantryItem> findAll() {
                return pantryItems;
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

        RecipeSummary recipeA =
                new RecipeSummary("1", "Chicken Curry");

        RecipeSummary recipeB =
                new RecipeSummary("2", "Chicken Omelette");

        RecipeSummary recipeC =
                new RecipeSummary("3", "Chicken Soup");

        RecipeSummary recipeD =
                new RecipeSummary("4", "Egg Salad");

        RecipeSummary recipeE =
                new RecipeSummary("5", "Unknown Recipe");

        Recipe curry = new Recipe(
                "1", "Chicken Curry",
                List.of(
                        new RecipeIngredient("Chicken", "200g"),
                        new RecipeIngredient("Egg", "1"),
                        new RecipeIngredient("Rice", "100g"),
                        new RecipeIngredient("Salt", "1 tsp")
                ));

        Recipe omelette = new Recipe(
                "2", "Chicken Omelette",
                List.of(
                        new RecipeIngredient("Chicken", "100g"),
                        new RecipeIngredient("Egg", "2"),
                        new RecipeIngredient("Tomato", "1")
                ));

        TestPresenter presenter = new TestPresenter();

        SearchRecipesInteractor interactor =
                new SearchRecipesInteractor(
                        repository,

                        ingredient -> switch (ingredient) {
                            case "Chicken" ->
                                    List.of(recipeA, recipeB,
                                            recipeC, recipeE);
                            case "Egg" ->
                                    List.of(recipeA, recipeB,
                                            recipeD, recipeE);
                            default -> List.of();
                        },

                        id -> switch (id) {
                            case "1" -> curry;
                            case "2" -> omelette;
                            default -> null;
                        },

                        presenter
                );

        // Test 1: Multi-ingredient intersection

        interactor.searchByIngredients(new SearchRecipesInputData(List.of("Chicken", "Egg")));

        List<String> resultIds = presenter.output
                .getRecipes()
                .stream()
                .map(RecipeSummaryOutputData::id)
                .toList();

        check(resultIds.size() == 3
                        && resultIds.containsAll(
                        List.of("1", "2", "5")),
                "multi-ingredient intersection");

        // Test 2: Exclude non-matching recipes

        check(!resultIds.contains("3")
                        && !resultIds.contains("4"),
                "exclude non-matching recipes");

        // Test 3: Match rate calculation

        RecipeMatchCalculator calculator =
                new RecipeMatchCalculator(pantryItems);

        check(Math.abs(calculator.calculate(curry)
                        - 0.5) < 0.000001,
                "partial ingredient match rate");

        check(Math.abs(calculator.calculate(omelette)
                        - 1.0) < 0.000001,
                "full ingredient match rate");

        // Test 4: Sort by match rate

        check(resultIds.get(0).equals("2")
                        && resultIds.get(1).equals("1"),
                "descending match rate sorting");

        // Test 5: Missing recipe details

        check(resultIds.get(2).equals("5"),
                "unavailable recipe details ranked last");

        // Test 6: Duplicate ingredient selection

        interactor.searchByIngredients(new SearchRecipesInputData(List.of("Chicken", "Egg", "Chicken")));

        check(presenter.output.getRecipes().size() == 3,
                "duplicate ingredient handling");

        // Test 7: No common recipes

        interactor.searchByIngredients(new SearchRecipesInputData(List.of("Chicken", "Unknown")));

        check(presenter.output.getRecipes().isEmpty(),
                "no common recipes");

        // Test 8: Empty selection

        interactor.searchByIngredients(new SearchRecipesInputData(List.of()));

        check("Please select an ingredient."
                        .equals(presenter.error),
                "empty ingredient selection");

        // Test 9: Case-insensitive ingredient matching

        Recipe caseTest = new Recipe(
                "6", "Case Test",
                List.of(
                        new RecipeIngredient(" chicken ", "100g"),
                        new RecipeIngredient("EGG", "1")
                ));

        check(calculator.calculate(caseTest) == 1.0,
                "case-insensitive ingredient matching");

        // Test 10: Zero-quantity inventory

        Recipe saltTest = new Recipe(
                "7", "Salt Test",
                List.of(
                        new RecipeIngredient("Salt", "1 tsp")
                ));

        check(calculator.calculate(saltTest) == 0.0,
                "exclude zero-quantity ingredients");

        System.out.println(
                "All multi-ingredient search tests passed.");
    }

    private static void check(
            boolean condition, String name) {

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
