
package use_case.pantry;

import entity.PantryItem;
import java.util.List;

/** Defines persistence operations for pantry items. */
public interface PantryRepository {

  /** Returns all pantry items. */
  List<PantryItem> findAll();

  /** Finds a pantry item by identifier. */
  PantryItem findById(String id);

  /** Saves or updates a pantry item. */
  void save(PantryItem item);

  /** Deletes a pantry item by identifier. */
  void deleteById(String id);
}
