package entity;

import java.util.List;
import java.util.Optional;

public class ShoppingListItem {

    private final String name;
    private final IngredientQuantity requiredQuantity;
    private final IngredientQuantity availableQuantity;
    private final IngredientQuantity missingQuantity;
    private final List<String> recipeAmounts;
    private boolean pantryEmpty = false;
    private List<IngredientQuantity> pantryQuantities = List.of();
    private boolean unitMismatch = false;

    private ShoppingListItem(
            String name,
            IngredientQuantity requiredQuantity,
            IngredientQuantity availableQuantity,
            IngredientQuantity missingQuantity,
            List<String> recipeAmounts) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Ingredient name is required.");
        }

        this.name = name.trim();
        this.requiredQuantity = requiredQuantity;
        this.availableQuantity = availableQuantity;
        this.missingQuantity = missingQuantity;
        this.recipeAmounts = List.copyOf(recipeAmounts);
    }

    // 保留旧方法，供现有代码和测试使用。
    public static ShoppingListItem toBuy(
            String name,
            IngredientQuantity missingQuantity) {

        validateMissingQuantity(missingQuantity);

        return new ShoppingListItem(
                name,
                null,
                null,
                missingQuantity,
                List.of());
    }

    // 新方法：同时保存需要量、库存量和缺少量。
    public static ShoppingListItem toBuy(
            String name,
            IngredientQuantity requiredQuantity,
            IngredientQuantity availableQuantity,
            IngredientQuantity missingQuantity) {

        if (requiredQuantity == null
                || availableQuantity == null) {
            throw new IllegalArgumentException(
                    "Required and available quantities are required.");
        }

        validateMissingQuantity(missingQuantity);

        if (!requiredQuantity.canCompareTo(availableQuantity)
                || !requiredQuantity.canCompareTo(missingQuantity)) {
            throw new IllegalArgumentException(
                    "Quantities must use compatible units.");
        }

        if (requiredQuantity.getAmount().signum() <= 0
                || availableQuantity.getAmount().signum() < 0) {
            throw new IllegalArgumentException(
                    "Required quantity must be positive "
                            + "and available quantity cannot be negative.");
        }

        if (requiredQuantity.getAmount()
                .subtract(availableQuantity.getAmount())
                .compareTo(missingQuantity.getAmount()) != 0) {
            throw new IllegalArgumentException(
                    "Missing quantity must equal required minus available.");
        }

        return new ShoppingListItem(
                name,
                requiredQuantity,
                availableQuantity,
                missingQuantity,
                List.of());
    }

    public static ShoppingListItem needsReview(
            String name,
            List<String> recipeAmounts) {

        return new ShoppingListItem(
                name,
                null,
                null,
                null,
                recipeAmounts);
    }

    private static void validateMissingQuantity(
            IngredientQuantity missingQuantity) {

        if (missingQuantity == null
                || missingQuantity.getAmount().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Missing quantity must be positive.");
        }
    }

    public static ShoppingListItem needsReview(
            String name,
            List<String> recipeAmounts,
            boolean pantryEmpty) {

        ShoppingListItem item = needsReview(name, recipeAmounts);
        item.pantryEmpty = pantryEmpty;
        return item;
    }

    public static ShoppingListItem needsReview(
            String name,
            List<String> recipeAmounts,
            List<IngredientQuantity> pantryQuantities,
            boolean unitMismatch) {

        ShoppingListItem item = needsReview(
                name,
                recipeAmounts,
                pantryQuantities.isEmpty());

        item.pantryQuantities = List.copyOf(pantryQuantities);
        item.unitMismatch = unitMismatch;

        return item;
    }

    public List<IngredientQuantity> getPantryQuantities() {
        return pantryQuantities;
    }

    public boolean hasUnitMismatch() {
        return unitMismatch;
    }

    public boolean isPantryEmpty() {
        return pantryEmpty;
    }

    public String getName() {
        return name;
    }

    public Optional<IngredientQuantity> getRequiredQuantity() {
        return Optional.ofNullable(requiredQuantity);
    }

    public Optional<IngredientQuantity> getAvailableQuantity() {
        return Optional.ofNullable(availableQuantity);
    }

    public Optional<IngredientQuantity> getMissingQuantity() {
        return Optional.ofNullable(missingQuantity);
    }

    public List<String> getRecipeAmounts() {
        return recipeAmounts;
    }

    public boolean requiresReview() {
        return missingQuantity == null;
    }
}
