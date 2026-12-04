package use_case.track_expiration;

import entity.PantryItem;
import entity.ShelfLifeEstimate;
import entity.StorageCondition;
import use_case.pantry.PantryRepository;
import entity.ExpirationResult;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TrackExpirationInteractor
        implements TrackExpirationInputBoundary {

    private final PantryRepository repository;
    private final TrackExpirationOutputBoundary presenter;
    private final ShelfLifeDataAccessInterface shelfLifeDataAccess;
    private final Clock clock;

    public TrackExpirationInteractor(
            PantryRepository repository,
            TrackExpirationOutputBoundary presenter,
            ShelfLifeDataAccessInterface shelfLifeDataAccess) {

        this(repository, presenter, shelfLifeDataAccess,
                Clock.systemDefaultZone());
    }

    public TrackExpirationInteractor(
            PantryRepository repository,
            TrackExpirationOutputBoundary presenter,
            ShelfLifeDataAccessInterface shelfLifeDataAccess,
            Clock clock) {

        this.repository = repository;
        this.presenter = presenter;
        this.shelfLifeDataAccess = shelfLifeDataAccess;
        this.clock = clock;
    }

    // Find out whether the date should be the purchase
    // date or the storage start date.
    @Override
    public Optional<ShelfLifeEstimate.DateBasis> getDateBasis(
            String itemId,
            StorageCondition storageCondition) {

        PantryItem item = repository.findById(itemId);

        if (item == null || storageCondition == null) {
            return Optional.empty();
        }

        Optional<ShelfLifeEstimate> estimate =
                shelfLifeDataAccess.getShelfLifeEstimate(
                        item.getName(),
                        storageCondition
                );

        return estimate.map(ShelfLifeEstimate::getDateBasis);
    }

    // Save the date in the correct field.
    @Override
    public void updateStorageInfo(
            String itemId,
            StorageCondition storageCondition,
            LocalDate referenceDate,
            ShelfLifeEstimate.DateBasis dateBasis) {

        PantryItem item = repository.findById(itemId);

        if (item == null) {
            presenter.presentError("Ingredient not found.");
            return;
        }

        if (storageCondition == null
                || referenceDate == null
                || dateBasis == null) {

            presenter.presentError(
                    "Please provide all storage information.");
            return;
        }

        if (referenceDate.isAfter(LocalDate.now(clock))) {
            presenter.presentError(
                    "The date cannot be in the future.");
            return;
        }

        // Check that the chosen date basis still matches
        // the FoodKeeper guidance.
        Optional<ShelfLifeEstimate.DateBasis> requiredBasis =
                getDateBasis(itemId, storageCondition);

        if (!requiredBasis.isPresent()) {
            presenter.presentError(
                    "No FoodKeeper estimate is available "
                            + "for this ingredient and storage condition.");
            return;
        }

        if (requiredBasis.get() != dateBasis) {
            presenter.presentError(
                    "The date type does not match "
                            + "the FoodKeeper guidance.");
            return;
        }

        item.setStorageCondition(storageCondition);

        if (dateBasis == ShelfLifeEstimate.DateBasis.PURCHASE_DATE) {
            item.setPurchaseDate(referenceDate);
            item.setStorageStartDate(null);
        } else {
            item.setStorageStartDate(referenceDate);
            item.setPurchaseDate(null);
        }

        repository.save(item);
        checkExpiration();
    }


    @Override
    public void updateExpirationDate(
            String itemId,
            LocalDate expirationDate) {

        PantryItem item = repository.findById(itemId);

        if (item == null) {
            presenter.presentError("Ingredient not found.");
            return;
        }

        if (expirationDate == null) {
            presenter.presentError(
                    "Please enter an expiration date.");
            return;
        }

        // Only allow manual entry when the date is unknown.
        if (item.getExpirationDate() != null) {
            presenter.presentError(
                    "This ingredient already has an expiration date.");
            return;
        }

        // Do not override a date that FoodKeeper can estimate.
        if (item.getStorageCondition() != null) {
            Optional<ShelfLifeEstimate> estimate =
                    shelfLifeDataAccess.getShelfLifeEstimate(
                            item.getName(),
                            item.getStorageCondition()
                    );

            if (estimate.isPresent()) {
                ShelfLifeEstimate shelfLife = estimate.get();

                LocalDate referenceDate =
                        shelfLife.getDateBasis()
                                == ShelfLifeEstimate.DateBasis.PURCHASE_DATE
                                ? item.getPurchaseDate()
                                : item.getStorageStartDate();

                if (referenceDate != null) {
                    presenter.presentError(
                            "FoodKeeper already provides an estimate "
                                    + "for this ingredient.");
                    return;
                }
            }
        }

        item.setExpirationDate(expirationDate);
        repository.save(item);

        // Immediately recalculate status and refresh UC4.
        checkExpiration();
    }

    @Override
    public void checkExpiration() {

        List<ExpirationResult> results = new ArrayList<>();
        LocalDate today = LocalDate.now(clock);

        try {
            for (PantryItem item : repository.findAll()) {

                LocalDate expirationDate =
                        item.getExpirationDate();

                boolean estimated = false;

                // Only estimate when the entered date is blank.
                if (expirationDate == null
                        && item.getStorageCondition() != null) {

                    Optional<ShelfLifeEstimate> estimate =
                            shelfLifeDataAccess.getShelfLifeEstimate(
                                    item.getName(),
                                    item.getStorageCondition()
                            );

                    if (estimate.isPresent()) {

                        ShelfLifeEstimate shelfLife =
                                estimate.get();

                        LocalDate referenceDate;

                        if (shelfLife.getDateBasis()
                                == ShelfLifeEstimate.DateBasis.PURCHASE_DATE) {

                            referenceDate = item.getPurchaseDate();

                        } else {

                            referenceDate = item.getStorageStartDate();
                        }

                        if (referenceDate != null) {

                            expirationDate =
                                    referenceDate.plusDays(
                                            shelfLife.getDays());

                            estimated = true;
                        }
                    }
                }

                ExpirationResult.Status status;

                if (expirationDate == null) {
                    status = ExpirationResult.Status.UNKNOWN;
                }
                else if (expirationDate.isBefore(today)) {
                    status = ExpirationResult.Status.EXPIRED;
                }
                else if (!expirationDate.isAfter(today.plusDays(3))) {
                    status = ExpirationResult.Status.EXPIRING_SOON;
                }
                else {
                    status = ExpirationResult.Status.SAFE;
                }

                results.add(new ExpirationResult(
                        item,
                        expirationDate,
                        estimated,
                        status
                ));
            }

            presenter.presentExpirationResults(
                    new TrackExpirationOutputData(results)
            );

        } catch (RuntimeException exception) {

            presenter.presentError(
                    "Unable to check expiration dates: "
                            + exception.getMessage()
            );
        }
    }

    /**
     * Deletes an expired ingredient from the pantry.
     *
     * @param itemId the ID of the ingredient to delete
     */
    @Override
    public void deleteExpiredIngredient(String itemId) {
        if (itemId == null || itemId.isBlank()) {
            presenter.presentError("Invalid ingredient ID.");
            return;
        }

        PantryItem item = repository.findById(itemId);

        if (item == null) {
            presenter.presentError("Ingredient not found.");
            return;
        }

        try {
            LocalDate expirationDate = item.getExpirationDate();

            // Calculate an estimated expiration date if necessary.
            if (expirationDate == null
                    && item.getStorageCondition() != null) {

                Optional<ShelfLifeEstimate> estimate =
                        shelfLifeDataAccess.getShelfLifeEstimate(
                                item.getName(),
                                item.getStorageCondition()
                        );

                if (estimate.isPresent()) {
                    ShelfLifeEstimate shelfLife = estimate.get();

                    LocalDate referenceDate;

                    if (shelfLife.getDateBasis()
                            == ShelfLifeEstimate.DateBasis.PURCHASE_DATE) {
                        referenceDate = item.getPurchaseDate();
                    } else {
                        referenceDate = item.getStorageStartDate();
                    }

                    if (referenceDate != null) {
                        expirationDate =
                                referenceDate.plusDays(shelfLife.getDays());
                    }
                }
            }

            // Only expired ingredients can be deleted through UC4.
            if (expirationDate == null
                    || !expirationDate.isBefore(LocalDate.now(clock))) {
                presenter.presentError(
                        "Only expired ingredients can be deleted here.");
                return;
            }

            repository.deleteById(itemId);

            // Refresh the expiration results after deletion.
            checkExpiration();

        } catch (RuntimeException exception) {
            presenter.presentError(
                    "Unable to delete ingredient: "
                            + exception.getMessage()
            );
        }
    }
}
