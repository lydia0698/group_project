package interface_adapter.track_expiration;

import java.time.LocalDate;
import use_case.track_expiration.TrackExpirationInputBoundary;

/** Forwards expiration tracking requests from the view to the use case. */
public class TrackExpirationController {

  private final TrackExpirationInputBoundary interactor;

  /** Creates a controller for the expiration tracking input boundary. */
  public TrackExpirationController(TrackExpirationInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Requests a refresh of pantry expiration statuses. */
  public void checkExpiration() {
    interactor.checkExpiration();
  }

  /** Submits a manually entered expiration date for the given ingredient. */
  public void updateExpirationDate(String itemId, LocalDate expirationDate) {

    interactor.updateExpirationDate(itemId, expirationDate);
  }

  /** Requests deletion of the expired ingredient with the given ID. */
  public void deleteExpiredIngredient(String itemId) {
    interactor.deleteExpiredIngredient(itemId);
  }
}
