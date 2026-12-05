package interface_adapter.search_shopping_recipes;

import interface_adapter.common.BackgroundTaskExecutor;
import interface_adapter.common.UiExecutor;
import use_case.search_shopping_recipes.SearchShoppingRecipesInputBoundary;
import use_case.search_shopping_recipes.SearchShoppingRecipesInputData;

public class SearchShoppingRecipesController {

    private final SearchShoppingRecipesInputBoundary interactor;
    private final SearchShoppingRecipesViewModel viewModel;
    private final UiExecutor uiExecutor;
    private final BackgroundTaskExecutor backgroundExecutor;

    public SearchShoppingRecipesController(
            SearchShoppingRecipesInputBoundary interactor,
            SearchShoppingRecipesViewModel viewModel,
            UiExecutor uiExecutor,
            BackgroundTaskExecutor backgroundExecutor) {

        this.interactor = interactor;
        this.viewModel = viewModel;
        this.uiExecutor = uiExecutor;
        this.backgroundExecutor = backgroundExecutor;
    }

    public void search(String query) {
        if (!uiExecutor.isUiThread()) {
            uiExecutor.execute(() -> search(query));
            return;
        }

        if (viewModel.isLoading()) {
            return;
        }

        SearchShoppingRecipesInputData inputData =
                new SearchShoppingRecipesInputData(query);

        viewModel.startLoading();

        backgroundExecutor.execute(
                () -> interactor.execute(inputData),
                failure -> viewModel.setError(
                        "Unable to search recipes. "
                                + "Please try again."));
    }
}
