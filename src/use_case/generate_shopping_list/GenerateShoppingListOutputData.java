package use_case.generate_shopping_list;

import java.util.List;

public final class GenerateShoppingListOutputData {

    private final String recipeName;
    private final List<ShoppingListItemOutputData> items;

    public GenerateShoppingListOutputData(
            String recipeName,
            List<ShoppingListItemOutputData> items) {

        this.recipeName = recipeName;
        this.items = List.copyOf(items);
    }

    public String getRecipeName() {
        return recipeName;
    }

    public List<ShoppingListItemOutputData> getItems() {
        return items;
    }

    public List<String> getMissingIngredients() {
        return items.stream()
                .filter(item -> !item.requiresReview())
                .map(ShoppingListItemOutputData::getName)
                .toList();
    }
}