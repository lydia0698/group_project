package use_case.generate_shopping_list;

/** Receives shopping list results and errors for presentation. */
public interface GenerateShoppingListOutputBoundary {

  /** Presents the successful use case result. */
  void presentSuccess(GenerateShoppingListOutputData outputData);

  /** Presents an error encountered while executing the use case. */
  void presentError(String errorMessage);
}
