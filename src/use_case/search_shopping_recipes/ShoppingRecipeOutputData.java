package use_case.search_shopping_recipes;

/**
 * Raw recipe search result without domain entities.
 */
public final class ShoppingRecipeOutputData {

    private final String id;
    private final String name;
    private final String imageUrl;

    public ShoppingRecipeOutputData(
            String id,
            String name,
            String imageUrl) {

        this.id = id;
        this.name = name;
        this.imageUrl = imageUrl;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}