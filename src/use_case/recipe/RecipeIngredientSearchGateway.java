package use_case.recipe;

import entity.RecipeSummary;
import java.util.List;

public interface RecipeIngredientSearchGateway {

    List<RecipeSummary> searchByIngredient(String ingredient);
}