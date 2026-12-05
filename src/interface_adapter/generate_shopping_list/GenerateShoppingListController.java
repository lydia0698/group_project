package interface_adapter.generate_shopping_list;

import interface_adapter.common.BackgroundTaskExecutor;
import interface_adapter.common.UiExecutor;
import use_case.generate_shopping_list.GenerateShoppingListInputBoundary;
import use_case.generate_shopping_list.GenerateShoppingListInputData;

import java.util.Map;

public class GenerateShoppingListController {

    private final GenerateShoppingListInputBoundary interactor;
    private final GenerateShoppingListViewModel viewModel;
    private final UiExecutor uiExecutor;
    private final BackgroundTaskExecutor backgroundExecutor;

    public GenerateShoppingListController(
            GenerateShoppingListInputBoundary interactor,
            GenerateShoppingListViewModel viewModel,
            UiExecutor uiExecutor,
            BackgroundTaskExecutor backgroundExecutor) {

        this.interactor = interactor;
        this.viewModel = viewModel;
        this.uiExecutor = uiExecutor;
        this.backgroundExecutor = backgroundExecutor;
    }

    public void generate(String recipeId) {
        generate(recipeId, Map.of());
    }

    public void generate(
            String recipeId,
            Map<String, String> confirmedAmounts) {

        generate(recipeId, confirmedAmounts, false);
    }

    public void confirmQuantity(
            String recipeId,
            Map<String, String> confirmedAmounts) {

        generate(recipeId, confirmedAmounts, true);
    }

    private void generate(
            String recipeId,
            Map<String, String> confirmedAmounts,
            boolean preservePurchases) {

        Map<String, String> snapshot =
                Map.copyOf(confirmedAmounts);

        if (!uiExecutor.isUiThread()) {
            uiExecutor.execute(
                    () -> generate(
                            recipeId,
                            snapshot,
                            preservePurchases));
            return;
        }

        if (viewModel.isLoading()) {
            return;
        }

        GenerateShoppingListInputData inputData =
                new GenerateShoppingListInputData(
                        recipeId,
                        snapshot);

        viewModel.startLoading(preservePurchases);

        backgroundExecutor.execute(
                () -> interactor.execute(inputData),
                failure -> viewModel.setError(
                        "Unable to generate the shopping list. "
                                + "Please try again."));
    }
}
