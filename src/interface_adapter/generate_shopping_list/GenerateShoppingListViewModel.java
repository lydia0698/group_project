package interface_adapter.generate_shopping_list;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

public class GenerateShoppingListViewModel {

    private String recipeName = "";
    private List<String> missingIngredients = List.of();
    private List<ShoppingListRow> rows = List.of();
    private String message = "";
    private String errorMessage = "";
    private boolean loading = false;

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

    public void startLoading() {
        loading = true;
        recipeName = "";
        missingIngredients = List.of();
        rows = List.of();
        message = "Loading recipe...";
        errorMessage = "";

        notifyStateChanged();
    }

    // 保留旧方法，兼容现有调用。
    public void setResult(
            String recipeName,
            List<String> missingIngredients,
            String message) {

        List<ShoppingListRow> legacyRows = missingIngredients.stream()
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

    // 新方法：同时保存原有列表和表格数据。
    public void setResult(
            String recipeName,
            List<String> missingIngredients,
            List<ShoppingListRow> rows,
            String message) {

        loading = false;
        this.recipeName = recipeName;
        this.missingIngredients = List.copyOf(missingIngredients);
        this.rows = List.copyOf(rows);
        this.message = message;
        errorMessage = "";

        notifyStateChanged();
    }

    public void setError(String errorMessage) {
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
}
