package test;

import data_access.TheMealDbGateway;
import entity.Recipe;
import entity.RecipeSummary;

import java.util.List;

public class RecipeIngredientSearchTest {

    public static void main(String[] args) {

        TheMealDbGateway gateway = new TheMealDbGateway();

        List<RecipeSummary> recipes =
                gateway.searchByIngredient("chicken_breast");

        if (recipes.isEmpty()) {
            throw new AssertionError("No recipes found");
        }

        System.out.println("Recipes found: " + recipes.size());

        for (RecipeSummary summary : recipes) {
            System.out.println(summary.getId() + " - "
                    + summary.getName());

            System.out.println(summary.getImageUrl());

            if (summary.getImageUrl().isBlank()) {
                throw new AssertionError("Missing image URL");
            }
        }

        System.out.println("PASS: ingredient search");

        Recipe recipe = gateway.findById(recipes.get(0).getId());

        if (recipe == null || recipe.getInstructions().isBlank()) {
            throw new AssertionError("Missing instructions");
        }

        System.out.println("\nRecipe: " + recipe.getName());
        System.out.println(recipe.getInstructions());

        System.out.println("PASS: recipe instructions");

        if (!gateway.searchByIngredient("zzzzinvalid").isEmpty()) {
            throw new AssertionError("Expected empty results");
        }

        System.out.println("PASS: no matching recipes");
    }
}