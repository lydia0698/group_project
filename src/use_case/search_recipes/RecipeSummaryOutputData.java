package use_case.search_recipes;

/** Carries one recipe search result from the use case to its presenter. */
public record RecipeSummaryOutputData(String id, String name, String imageUrl) {}
