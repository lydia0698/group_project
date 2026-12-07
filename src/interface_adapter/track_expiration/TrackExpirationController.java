package interface_adapter.track_expiration;

import java.time.LocalDate;
import use_case.track_expiration.TrackExpirationInputBoundary;

public class TrackExpirationController {

  private final TrackExpirationInputBoundary interactor;

  public TrackExpirationController(TrackExpirationInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void checkExpiration() {
    interactor.checkExpiration();
  }

  public void updateExpirationDate(String itemId, LocalDate expirationDate) {

    interactor.updateExpirationDate(itemId, expirationDate);
  }

  public void deleteExpiredIngredient(String itemId) {
    interactor.deleteExpiredIngredient(itemId);
  }
}
