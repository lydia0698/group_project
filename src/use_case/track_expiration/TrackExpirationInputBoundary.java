package use_case.track_expiration;

import entity.ShelfLifeEstimate;
import entity.StorageCondition;
import java.time.LocalDate;
import java.util.Optional;

public interface TrackExpirationInputBoundary {
    void checkExpiration();

    Optional<ShelfLifeEstimate.DateBasis> getDateBasis(
            String itemId,
            StorageCondition storageCondition
    );

    void updateStorageInfo(
            String itemId,
            StorageCondition storageCondition,
            LocalDate referenceDate,
            ShelfLifeEstimate.DateBasis dateBasis
    );

    void updateExpirationDate(String itemId, LocalDate expirationDate);

    /**
     * Deletes an expired ingredient from the pantry.
     *
     * @param itemId the ID of the ingredient to delete
     */
    void deleteExpiredIngredient(String itemId);
}
