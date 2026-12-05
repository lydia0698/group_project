package interface_adapter.search_shopping_recipes;

import use_case.search_shopping_recipes.SearchShoppingRecipesInputBoundary;
import use_case.search_shopping_recipes.SearchShoppingRecipesInputData;
import java.util.Objects;

public final class SearchShoppingRecipesController {
    private final SearchShoppingRecipesInputBoundary interactor;

    public SearchShoppingRecipesController(
            SearchShoppingRecipesInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void search(String query) {
        interactor.execute(new SearchShoppingRecipesInputData(query));
    }
}
