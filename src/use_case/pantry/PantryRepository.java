package use_case.pantry;

import entity.PantryItem;
import java.util.List;

/** Defines persistence operations for pantry items. */
public interface PantryRepository {

  /** Returns all pantry items. */
  List<PantryItem> findAll();

  /** Returns the pantry item with the requested identifier. */
  PantryItem findById(String id);

  /** Saves a pantry item. */
  void save(PantryItem item);

  /** Deletes the pantry item with the requested identifier. */
  void deleteById(String id);
}
