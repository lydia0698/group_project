package use_case.track_expiration;

import java.time.LocalDate;

public interface TrackExpirationInputBoundary {

    void checkExpiration();

    void updateExpirationDate(
            String itemId,
            LocalDate expirationDate);

    void deleteExpiredIngredient(String itemId);
}
