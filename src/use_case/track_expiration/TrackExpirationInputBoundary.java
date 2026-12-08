package use_case.track_expiration;

import java.time.LocalDate;

/** Defines the operations for tracking pantry ingredient expiration. */
public interface TrackExpirationInputBoundary {

  /** Checks the expiration status of pantry ingredients. */
  void checkExpiration();

  /** Records a manual expiration date for a pantry ingredient. */
  void updateExpirationDate(String itemId, LocalDate expirationDate);

  /** Requests deletion of an expired pantry ingredient. */
  void deleteExpiredIngredient(String itemId);
}
