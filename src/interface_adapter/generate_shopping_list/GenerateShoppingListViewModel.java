package interface_adapter.generate_shopping_list;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class GenerateShoppingListViewModel {

    public static final String PURCHASES_CHANGED = "purchases";

    private String recipeName = "";
    private List<String> missingIngredients = List.of();
    private List<ShoppingListRow> rows = List.of();
    private String message = "";
    private String errorMessage = "";
    private boolean loading = false;

    private final Set<PurchaseKey> purchasedRows =
            new HashSet<>();

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    public String getRecipeName() {
        return recipeName;
    }

    public List<String> getMissingIngredients() {
        return missingIngredients;
    }

    public List<ShoppingListRow> getRows() {
        return rows;
    }

    public String getMessage() {
        return message;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isLoading() {
        return loading;
    }

    public boolean isPurchased(ShoppingListRow row) {
        return purchasedRows.contains(PurchaseKey.from(row));
    }

    public void setPurchased(int rowIndex, boolean purchased) {
        if (rowIndex < 0 || rowIndex >= rows.size()) {
            return;
        }

        PurchaseKey key =
                PurchaseKey.from(rows.get(rowIndex));

        boolean changed = purchased
                ? purchasedRows.add(key)
                : purchasedRows.remove(key);

        if (changed) {
            support.firePropertyChange(
                    PURCHASES_CHANGED, null, null);
        }
    }

    public void startLoading() {
        startLoading(false);
    }

    public void startLoading(boolean preservePurchases) {
        if (!preservePurchases) {
            purchasedRows.clear();
        }

        loading = true;
        recipeName = "";
        missingIngredients = List.of();
        rows = List.of();
        message = "Loading recipe...";
        errorMessage = "";

        notifyStateChanged();
    }

    public void setResult(
            String recipeName,
            List<String> missingIngredients,
            String message) {

        List<ShoppingListRow> legacyRows =
                missingIngredients.stream()
                        .map(text -> new ShoppingListRow(
                                text,
                                "Not available",
                                "Not available",
                                "Check quantity",
                                true))
                        .toList();

        setResult(
                recipeName,
                missingIngredients,
                legacyRows,
                message);
    }

    public void setResult(
            String recipeName,
            List<String> missingIngredients,
            List<ShoppingListRow> rows,
            String message) {

        loading = false;
        this.recipeName = recipeName;
        this.missingIngredients =
                List.copyOf(missingIngredients);

        this.rows = List.copyOf(rows);

        // Keep marks only for rows whose displayed details are unchanged.
        purchasedRows.retainAll(
                this.rows.stream()
                        .map(PurchaseKey::from)
                        .collect(Collectors.toSet()));

        this.message = message;
        errorMessage = "";

        notifyStateChanged();
    }

    public void setError(String errorMessage) {
        purchasedRows.clear();

        loading = false;
        recipeName = "";
        missingIngredients = List.of();
        rows = List.of();
        message = "";
        this.errorMessage = errorMessage;

        notifyStateChanged();
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {

        support.addPropertyChangeListener(listener);
    }

    private void notifyStateChanged() {
        support.firePropertyChange("state", null, null);
    }

    private record PurchaseKey(
            String ingredient,
            String required,
            String available,
            String toBuy,
            boolean requiresReview) {

        private static PurchaseKey from(ShoppingListRow row) {
            return new PurchaseKey(
                    row.getIngredient(),
                    row.getRequired(),
                    row.getAvailable(),
                    row.getToBuy(),
                    row.requiresReview());
        }
    }
}
