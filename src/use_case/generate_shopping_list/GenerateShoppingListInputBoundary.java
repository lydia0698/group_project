package use_case.generate_shopping_list;

/** Defines the entry point for shopping list generation. */
public interface GenerateShoppingListInputBoundary {

  /** Executes the use case with the supplied input values. */
  void execute(GenerateShoppingListInputData inputData);
}
