package data_access;

import entity.PantryItem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import use_case.pantry.PantryRepository;

/**
 * An in-memory implementation of the pantry repository.
 *
 * <p>Stores pantry items in a map and provides methods to retrieve, save, and delete items.
 */
public class InMemoryPantryRepository implements PantryRepository {

  private final Map<String, PantryItem> items = new HashMap<>();

  /**
   * Returns all pantry items stored in the repository.
   *
   * @return a list of all pantry items
   */
  @Override
  public synchronized List<PantryItem> findAll() {
    return new ArrayList<>(items.values());
  }

  /**
   * Finds a pantry item by its ID.
   *
   * @param id the ID of the pantry item
   * @return the matching pantry item, or null if not found
   */
  @Override
  public synchronized PantryItem findById(String id) {
    return items.get(id);
  }

  /**
   * Saves a pantry item to the repository.
   *
   * <p>If an item with the same ID already exists, it is replaced.
   *
   * @param item the pantry item to save
   */
  @Override
  public synchronized void save(PantryItem item) {
    items.put(item.getId(), item);
  }

  /**
   * Deletes a pantry item using its ID.
   *
   * @param id the ID of the pantry item to delete
   */
  @Override
  public synchronized void deleteById(String id) {
    items.remove(id);
  }
}
