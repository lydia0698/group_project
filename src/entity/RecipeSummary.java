package entity;

/** Contains basic recipe information for search results. */
public class RecipeSummary {
  private final String id;
  private final String name;
  private final String imageUrl;

  /** Creates the entity from the supplied values. */
  public RecipeSummary(String id, String name) {
    this(id, name, "");
  }

  /** Creates the entity from the supplied values. */
  public RecipeSummary(String id, String name, String imageUrl) {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("Recipe ID is required.");
    }

    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Recipe name is required.");
    }

    this.id = id.trim();
    this.name = name.trim();
    this.imageUrl = imageUrl == null ? "" : imageUrl.trim();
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
