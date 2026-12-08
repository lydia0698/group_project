
package use_case.manage_pantry;

/** Defines how pantry use case results are presented. */
public interface ManagePantryOutputBoundary {

  /** Presents a successful result. */
  void presentSuccess(ManagePantryOutputData outputData);

  /** Presents an error result. */
  void presentError(String errorMessage);
}
