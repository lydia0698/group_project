package interface_adapter.generate_shopping_list;

import use_case.generate_shopping_list.GenerateShoppingListInputBoundary;
import use_case.generate_shopping_list.GenerateShoppingListInputData;

import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class GenerateShoppingListController {

    private final GenerateShoppingListInputBoundary interactor;
    private final GenerateShoppingListViewModel viewModel;

    public GenerateShoppingListController(
            GenerateShoppingListInputBoundary interactor,
            GenerateShoppingListViewModel viewModel) {

        this.interactor = interactor;
        this.viewModel = viewModel;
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

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(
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

        SwingWorker<Void, Void> worker =
                new SwingWorker<Void, Void>() {

                    @Override
                    protected Void doInBackground() {
                        interactor.execute(inputData);
                        return null;
                    }

                    @Override
                    protected void done() {
                        try {
                            get();
                        } catch (InterruptedException exception) {
                            Thread.currentThread().interrupt();

                            viewModel.setError(
                                    "Generating the shopping list was interrupted.");

                        } catch (ExecutionException exception) {
                            viewModel.setError(
                                    "Unable to generate the shopping list. "
                                            + "Please try again.");
                        }
                    }
                };

        worker.execute();
    }
}
