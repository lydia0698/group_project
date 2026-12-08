package interface_adapter.search_shopping_recipes;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/** Stores recipe search display state and notifies listeners. */
public class SearchShoppingRecipesViewModel {

  private List<ShoppingSearchOption> recipes = List.of();
  private String message = "Search for a recipe by name.";
  private String errorMessage = "";
  private boolean loading;

  private final PropertyChangeSupport support = new PropertyChangeSupport(this);

  public List<ShoppingSearchOption> getRecipes() {
    return recipes;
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

  /** Starts loading and resets the displayed result state. */
  public void startLoading() {
    loading = true;
    recipes = List.of();
    message = "Searching recipes...";
    errorMessage = "";

    support.firePropertyChange("state", null, null);
  }

  /** Stores recipe search results and notifies listeners. */
  public void setResults(List<ShoppingSearchOption> recipes, String message) {

    loading = false;
    this.recipes = List.copyOf(recipes);
    this.message = message;
    errorMessage = "";

    support.firePropertyChange("state", null, null);
  }

  /** Stores an error and clears the displayed results. */
  public void setError(String errorMessage) {
    loading = false;
    recipes = List.of();
    message = "";
    this.errorMessage = errorMessage;

    support.firePropertyChange("state", null, null);
  }

  /** Registers a listener for display state changes. */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}
