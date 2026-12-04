
package use_case.search_recipes;

import entity.PantryItem;
import entity.Recipe;
import entity.RecipeSummary;
import use_case.pantry.PantryRepository;
import use_case.recipe.RecipeGateway;
import use_case.recipe.RecipeIngredientSearchGateway;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SearchRecipesInteractor
        implements SearchRecipesInputBoundary {

    private final PantryRepository pantryRepository;
    private final RecipeIngredientSearchGateway searchGateway;
    private final RecipeGateway recipeGateway;
    private final SearchRecipesOutputBoundary presenter;

    public SearchRecipesInteractor(
            PantryRepository pantryRepository,
            RecipeIngredientSearchGateway searchGateway,
            RecipeGateway recipeGateway,
            SearchRecipesOutputBoundary presenter) {

        this.pantryRepository = pantryRepository;
        this.searchGateway = searchGateway;
        this.recipeGateway = recipeGateway;
        this.presenter = presenter;
    }

    @Override
    public void loadPantryIngredients() {

        List<String> ingredients = pantryRepository.findAll()
                .stream()
                .map(PantryItem::getName)
                .distinct()
                .sorted()
                .toList();

        presenter.presentPantryIngredients(
                new SearchRecipesOutputData(
                        ingredients, List.of(), null));
    }

    @Override
    public void searchByIngredient(String ingredient) {

        if (ingredient == null || ingredient.isBlank()) {
            presenter.presentError("Please select an ingredient.");
            return;
        }

        searchByIngredients(List.of(ingredient));
    }

    public void searchByIngredients(List<String> ingredients) {

        if (ingredients == null || ingredients.isEmpty()) {
            presenter.presentError("Please select an ingredient.");
            return;
        }

        Set<String> uniqueIngredients = new LinkedHashSet<>();

        for (String ingredient : ingredients) {

            if (ingredient == null || ingredient.isBlank()) {
                presenter.presentError("Invalid ingredient.");
                return;
            }

            uniqueIngredients.add(ingredient.trim());
        }

        try {

            List<RecipeSummary> recipes =
                    findMatchingRecipes(uniqueIngredients);

            recipes = sortByMatchRate(recipes);

            presenter.presentSearchResults(
                    new SearchRecipesOutputData(
                            List.of(), recipes, null));

        } catch (IllegalStateException | IllegalArgumentException e) {

            presenter.presentError("Unable to search for recipes.");
        }
    }

    private List<RecipeSummary> findMatchingRecipes(
            Set<String> ingredients) {

        Map<String, RecipeSummary> matchingRecipes =
                new LinkedHashMap<>();

        boolean firstIngredient = true;

        for (String ingredient : ingredients) {

            List<RecipeSummary> results =
                    searchGateway.searchByIngredient(ingredient);

            if (firstIngredient) {

                for (RecipeSummary recipe : results) {
                    matchingRecipes.put(
                            recipe.getId(), recipe);
                }

                firstIngredient = false;

            } else {

                Set<String> currentRecipeIds = new HashSet<>();

                for (RecipeSummary recipe : results) {
                    currentRecipeIds.add(recipe.getId());
                }

                matchingRecipes.keySet()
                        .retainAll(currentRecipeIds);
            }

            // Stop searching if no common recipes remain.

            if (matchingRecipes.isEmpty()) {
                break;
            }
        }

        return new ArrayList<>(matchingRecipes.values());
    }

    private List<RecipeSummary> sortByMatchRate(
            List<RecipeSummary> recipes) {

        if (recipes.size() <= 1) {
            return recipes;
        }

        RecipeMatchCalculator calculator =
                new RecipeMatchCalculator(
                        pantryRepository.findAll());

        Map<String, Double> matchRates =
                new LinkedHashMap<>();

        for (RecipeSummary summary : recipes) {

            double matchRate = -1.0;

            try {
                Recipe recipe =
                        recipeGateway.findById(summary.getId());

                if (recipe != null) {
                    matchRate = calculator.calculate(recipe);
                }

            } catch (IllegalStateException | IllegalArgumentException e) {
                // Recipes with unavailable details are ranked last.
            }

            matchRates.put(summary.getId(), matchRate);
        }

        List<RecipeSummary> sortedRecipes =
                new ArrayList<>(recipes);

        sortedRecipes.sort((first, second) ->
                Double.compare(
                        matchRates.get(second.getId()),
                        matchRates.get(first.getId())));

        return sortedRecipes;
    }

    @Override
    public void selectRecipe(String recipeId) {

        if (recipeId == null || recipeId.isBlank()) {
            presenter.presentError("Please select a recipe.");
            return;
        }

        try {

            Recipe recipe = recipeGateway.findById(recipeId);

            if (recipe == null) {
                presenter.presentError("Recipe not found.");
                return;
            }

            presenter.presentRecipeDetails(
                    new SearchRecipesOutputData(
                            List.of(), List.of(), recipe));

        } catch (IllegalStateException | IllegalArgumentException e) {

            presenter.presentError(
                    "Unable to retrieve recipe details.");
        }
    }
}
