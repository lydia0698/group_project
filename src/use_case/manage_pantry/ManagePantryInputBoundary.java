
package use_case.manage_pantry;

/** Defines actions supported by the pantry use case. */
public interface ManagePantryInputBoundary {

  /** Adds a pantry item. */
  void addItem(ManagePantryInputData inputData);

  /** Updates a pantry item. */
  void updateItem(ManagePantryInputData inputData);

  /** Removes a pantry item. */
  void removeItem(String itemId);

  /** Lists pantry items. */
  void listItems();
}
