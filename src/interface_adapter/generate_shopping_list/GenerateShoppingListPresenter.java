package interface_adapter.generate_shopping_list;

import use_case.generate_shopping_list.ShoppingQuantityOutputData;
import use_case.generate_shopping_list.ShoppingListItemOutputData;
import use_case.generate_shopping_list.GenerateShoppingListOutputBoundary;
import use_case.generate_shopping_list.GenerateShoppingListOutputData;
import interface_adapter.common.UiExecutor;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class GenerateShoppingListPresenter
        implements GenerateShoppingListOutputBoundary {

    private final GenerateShoppingListViewModel viewModel;
    private final UiExecutor uiExecutor;

    public GenerateShoppingListPresenter(
            GenerateShoppingListViewModel viewModel,
            UiExecutor uiExecutor) {

        this.viewModel = viewModel;
        this.uiExecutor = uiExecutor;
    }

    @Override
    public void presentSuccess(
            GenerateShoppingListOutputData outputData) {

        List<String> descriptions = new ArrayList<>();
        List<ShoppingListRow> tableRows = new ArrayList<>();
        boolean hasReviewItems = false;

        for (ShoppingListItemOutputData item : outputData.getItems()) {
            if (item.requiresReview()) {
                hasReviewItems = true;

                String recipeAmount = formatRecipeAmounts(item);

                descriptions.add(
                        "Check amount: " + item.getName()
                                + " (recipe: " + recipeAmount + ")");

                boolean noStock = item.isPantryEmpty();

                boolean hasRecipeAmount = item.getRecipeAmounts()
                        .stream()
                        .anyMatch(amount -> !amount.isBlank());

                String available;

                if (!item.getPantryQuantities().isEmpty()) {
                    available = String.join(
                            " + ",
                            item.getPantryQuantities().stream()
                                    .map(this::formatQuantity)
                                    .toList());
                } else {
                    available = noStock ? "0" : "Check pantry";
                }

                String toBuy;

                if (noStock && hasRecipeAmount) {
                    toBuy = recipeAmount;
                } else if (item.hasUnitMismatch()) {
                    toBuy = "Check units";
                } else {
                    toBuy = "Confirm amount";
                }

                tableRows.add(new ShoppingListRow(
                        item.getName(),
                        recipeAmount,
                        available,
                        toBuy,
                        true));
            } else {
                String required = item.getRequiredQuantity()
                        .map(this::formatQuantity)
                        .orElse("Not available");

                String available = item.getAvailableQuantity()
                        .map(this::formatQuantity)
                        .orElse("Not available");

                String missing = formatQuantity(
                        item.getMissingQuantity().orElseThrow());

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
                    "Select a highlighted ingredient to confirm its "
                            + "amount or check its units.";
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

    private String formatQuantity(ShoppingQuantityOutputData quantity) {
        BigDecimal actual = quantity.getAmount();

        BigDecimal displayed = actual.round(
                new MathContext(6, RoundingMode.HALF_UP));

        String prefix = displayed.compareTo(actual) == 0
                ? ""
                : "≈ ";

        return prefix
                + displayed.stripTrailingZeros().toPlainString()
                + " "
                + quantity.getUnit();
    }

    private String formatRecipeAmounts(ShoppingListItemOutputData item) {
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
        uiExecutor.execute(update);
    }
}
