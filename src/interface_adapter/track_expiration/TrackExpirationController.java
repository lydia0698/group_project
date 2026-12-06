package interface_adapter.track_expiration;

import use_case.track_expiration.TrackExpirationInputBoundary;

import java.time.LocalDate;

public class TrackExpirationController {

    private final TrackExpirationInputBoundary interactor;

    public TrackExpirationController(
            TrackExpirationInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void checkExpiration() {
        interactor.checkExpiration();
    }

    public void updateExpirationDate(
            String itemId,
            LocalDate expirationDate) {

        interactor.updateExpirationDate(
                itemId,
                expirationDate);
    }

    public void deleteExpiredIngredient(String itemId) {
        interactor.deleteExpiredIngredient(itemId);
    }
}
