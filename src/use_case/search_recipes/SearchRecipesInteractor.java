package use_case.search_recipes;

import entity.PantryItem;
import entity.Recipe;
import entity.RecipeSummary;
import use_case.pantry.PantryRepository;
import use_case.recipe.RecipeGateway;
import use_case.recipe.RecipeIngredientSearchGateway;

import java.util.List;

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

        try {
            List<RecipeSummary> recipes =
                    searchGateway.searchByIngredient(ingredient);

            presenter.presentSearchResults(
                    new SearchRecipesOutputData(
                            List.of(), recipes, null));

        } catch (IllegalStateException | IllegalArgumentException e) {
            presenter.presentError("Unable to search for recipes.");
        }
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
            presenter.presentError("Unable to retrieve recipe details.");
        }
    }
}