package interface_adapter.search_recipes;

import entity.Recipe;
import entity.RecipeSummary;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

public class SearchRecipesViewModel {

    private List<String> pantryIngredients = List.of();
    private List<RecipeSummary> recipes = List.of();
    private Recipe selectedRecipe;
    private String errorMessage = "";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    public List<String> getPantryIngredients() {
        return pantryIngredients;
    }

    public void setPantryIngredients(List<String> ingredients) {
        this.pantryIngredients = List.copyOf(ingredients);
    }

    public List<RecipeSummary> getRecipes() {
        return recipes;
    }

    public void setRecipes(List<RecipeSummary> recipes) {
        this.recipes = List.copyOf(recipes);
    }

    public Recipe getSelectedRecipe() {
        return selectedRecipe;
    }

    public void setSelectedRecipe(Recipe selectedRecipe) {
        this.selectedRecipe = selectedRecipe;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void firePropertyChanged() {
        support.firePropertyChange("state", null, this);
    }
}