package interface_adapter.search_shopping_recipes;

/** Contains display information for a selectable recipe. */
public final class ShoppingSearchOption {

  private final String id;
  private final String name;
  private final String imageUrl;

  /** Creates the shopping search option. */
  public ShoppingSearchOption(String id, String name, String imageUrl) {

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

  @Override
  public String toString() {
    return name;
  }
}
