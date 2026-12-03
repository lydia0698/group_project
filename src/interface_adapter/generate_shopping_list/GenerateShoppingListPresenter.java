package interface_adapter.generate_shopping_list;

import entity.IngredientQuantity;
import entity.ShoppingListItem;
import use_case.generate_shopping_list.GenerateShoppingListOutputBoundary;
import use_case.generate_shopping_list.GenerateShoppingListOutputData;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

public class GenerateShoppingListPresenter
        implements GenerateShoppingListOutputBoundary {

    private final GenerateShoppingListViewModel viewModel;

    public GenerateShoppingListPresenter(
            GenerateShoppingListViewModel viewModel) {

        this.viewModel = viewModel;
    }

    @Override
    public void presentSuccess(
            GenerateShoppingListOutputData outputData) {

        List<String> descriptions = new ArrayList<>();
        List<ShoppingListRow> tableRows = new ArrayList<>();
        boolean hasReviewItems = false;

        for (ShoppingListItem item : outputData.getItems()) {
            if (item.requiresReview()) {
                hasReviewItems = true;

                String recipeAmount = formatRecipeAmounts(item);

                descriptions.add(
                        "Check amount: " + item.getName()
                                + " (recipe: " + recipeAmount + ")");

                tableRows.add(new ShoppingListRow(
                        item.getName(),
                        recipeAmount,
                        "Check pantry",
                        "Check quantity",
                        true));
            } else {
                String required = item.getRequiredQuantity()
                        .map(IngredientQuantity::toString)
                        .orElse("Not available");

                String available = item.getAvailableQuantity()
                        .map(IngredientQuantity::toString)
                        .orElse("Not available");

                String missing = item.getMissingQuantity()
                        .orElseThrow()
                        .toString();

                descriptions.add(
                        item.getName() + " - buy " + missing);

                tableRows.add(new ShoppingListRow(
                        item.getName(),
                        required,
                        available,
                        missing,
                        false));
            }
        }

        String message;

        if (tableRows.isEmpty()) {
            message =
                    "Pantry quantities cover all recipe requirements.";
        } else if (hasReviewItems) {
            message =
                    "Check the marked amounts against your pantry "
                            + "before shopping. Some quantities "
                            + "could not be compared.";
        } else {
            message =
                    "The table shows required, available, "
                            + "and missing quantities.";
        }

        List<String> finalDescriptions =
                List.copyOf(descriptions);

        List<ShoppingListRow> finalRows =
                List.copyOf(tableRows);

        updateViewModel(() -> viewModel.setResult(
                outputData.getRecipeName(),
                finalDescriptions,
                finalRows,
                message));
    }

    private String formatRecipeAmounts(ShoppingListItem item) {
        List<String> amounts = item.getRecipeAmounts()
                .stream()
                .map(amount -> amount.isBlank()
                        ? "not specified"
                        : amount.trim())
                .toList();

        return amounts.isEmpty()
                ? "not specified"
                : String.join(" + ", amounts);
    }

    @Override
    public void presentError(String errorMessage) {
        updateViewModel(
                () -> viewModel.setError(errorMessage));
    }

    private void updateViewModel(Runnable update) {
        if (SwingUtilities.isEventDispatchThread()) {
            update.run();
        } else {
            SwingUtilities.invokeLater(update);
        }
    }
}
