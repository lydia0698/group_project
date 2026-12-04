package test;

import data_access.InMemoryPantryRepository;
import entity.PantryItem;
import entity.ShelfLifeEstimate;
import entity.StorageCondition;
import use_case.track_expiration.*;
import entity.ExpirationResult;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

public class TrackExpirationInteractorTest {
    private static final LocalDate TODAY =
            LocalDate.of(2026, 11, 26);

    private static final Clock CLOCK =
            Clock.fixed(
                    Instant.parse("2026-11-26T12:00:00Z"),
                    ZoneOffset.UTC);

    public static void main(String[] args) {

        testEnteredExpiration();
        testExpired();
        testExpiringSoon();
        testSafe();
        testUnknown();
        testPurchaseDate();
        testStorageStartDate();
        testInvalidStorageInformation();

        System.out.println("All UC4 tests passed!");
    }

    private static PantryItem createItem(
            String id, String name, LocalDate date) {

        return new PantryItem(
                id,
                name,
                BigDecimal.ONE,
                "pcs",
                date);
    }

    // Fake presenter: records the interactor's output.
    private static class TestPresenter
            implements TrackExpirationOutputBoundary {

        private TrackExpirationOutputData output;
        private String error;

        @Override
        public void presentExpirationResults(
                TrackExpirationOutputData data) {
            output = data;
        }

        @Override
        public void presentError(String message) {
            error = message;
        }
    }

    // Fake FoodKeeper: controlled values for testing.
    private static class FakeFoodKeeper
            implements ShelfLifeDataAccessInterface {

        @Override
        public Optional<ShelfLifeEstimate>
        getShelfLifeEstimate(
                String name,
                StorageCondition condition) {

            if ("Butter".equals(name)
                    && condition
                    == StorageCondition.REFRIGERATION) {

                return Optional.of(new ShelfLifeEstimate(
                        30,
                        ShelfLifeEstimate.DateBasis.PURCHASE_DATE));
            }

            if ("Chicken".equals(name)
                    && condition
                    == StorageCondition.FREEZING) {

                return Optional.of(new ShelfLifeEstimate(
                        60,
                        ShelfLifeEstimate.DateBasis.STORAGE_START_DATE));
            }

            return Optional.empty();
        }

        @Override
        public OptionalInt getShelfLifeDays(
                String name,
                StorageCondition condition) {

            Optional<ShelfLifeEstimate> estimate =
                    getShelfLifeEstimate(name, condition);

            return estimate.isPresent()
                    ? OptionalInt.of(estimate.get().getDays())
                    : OptionalInt.empty();
        }
    }

    private static class TestContext {

        private final InMemoryPantryRepository repository =
                new InMemoryPantryRepository();

        private final TestPresenter presenter =
                new TestPresenter();

        private final TrackExpirationInteractor interactor =
                new TrackExpirationInteractor(
                        repository,
                        presenter,
                        new FakeFoodKeeper(),
                        CLOCK);
    }

    private static void assertTrue(
            boolean condition, String message) {

        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static ExpirationResult getOnlyResult(
            TestContext context) {

        assertTrue(context.presenter.error == null,
                "Unexpected error: " + context.presenter.error);

        assertTrue(context.presenter.output != null,
                "No output was presented");

        List<ExpirationResult> results =
                context.presenter.output.getResults();

        assertTrue(results.size() == 1,
                "Expected exactly one result");

        return results.get(0);
    }

    private static void testEnteredExpiration() {

        TestContext context = new TestContext();

        PantryItem item = createItem(
                "1", "Butter", TODAY.plusDays(5));

        // The entered date must take priority.
        item.setStorageCondition(StorageCondition.REFRIGERATION);
        item.setPurchaseDate(TODAY.minusDays(20));

        context.repository.save(item);
        context.interactor.checkExpiration();

        ExpirationResult result = getOnlyResult(context);

        assertTrue(result.getExpirationDate()
                        .equals(TODAY.plusDays(5)),
                "Entered date should take priority");

        assertTrue(!result.isEstimated(),
                "Entered date must not be marked estimated");

        System.out.println("PASS: Entered expiration");
    }

    private static void testExpired() {

        TestContext context = new TestContext();

        context.repository.save(createItem(
                "2", "Apple", TODAY.minusDays(1)));

        context.interactor.checkExpiration();

        assertTrue(getOnlyResult(context).getStatus()
                        == ExpirationResult.Status.EXPIRED,
                "Ingredient should be expired");

        System.out.println("PASS: Expired");
    }

    private static void testExpiringSoon() {

        TestContext context = new TestContext();

        context.repository.save(createItem(
                "3", "Apple", TODAY.plusDays(2)));

        context.interactor.checkExpiration();

        assertTrue(getOnlyResult(context).getStatus()
                        == ExpirationResult.Status.EXPIRING_SOON,
                "Ingredient should be expiring soon");

        System.out.println("PASS: Expiring soon");
    }

    private static void testSafe() {

        TestContext context = new TestContext();

        context.repository.save(createItem(
                "4", "Apple", TODAY.plusDays(10)));

        context.interactor.checkExpiration();

        assertTrue(getOnlyResult(context).getStatus()
                        == ExpirationResult.Status.SAFE,
                "Ingredient should be safe");

        System.out.println("PASS: No warning");
    }

    private static void testUnknown() {

        TestContext context = new TestContext();

        context.repository.save(createItem(
                "5", "Tomato", null));

        context.interactor.checkExpiration();

        ExpirationResult result = getOnlyResult(context);

        assertTrue(result.getStatus()
                        == ExpirationResult.Status.UNKNOWN,
                "Ingredient should have unknown status");

        assertTrue(result.getExpirationDate() == null,
                "Unknown date should be null");

        System.out.println("PASS: Unknown");
    }

    private static void testPurchaseDate() {

        TestContext context = new TestContext();

        PantryItem butter = createItem(
                "6", "Butter", null);

        context.repository.save(butter);

        context.interactor.updateStorageInfo(
                "6",
                StorageCondition.REFRIGERATION,
                LocalDate.of(2026, 11, 1),
                ShelfLifeEstimate.DateBasis.PURCHASE_DATE);

        ExpirationResult result = getOnlyResult(context);

        assertTrue(result.getExpirationDate().equals(
                        LocalDate.of(2026, 12, 1)),
                "Butter should use purchase date + 30 days");

        assertTrue(result.isEstimated(),
                "Butter should be marked estimated");

        assertTrue(context.repository.findById("6")
                        .getPurchaseDate()
                        .equals(LocalDate.of(2026, 11, 1)),
                "Purchase date should be saved");

        System.out.println("PASS: Purchase date");
    }

    private static void testStorageStartDate() {

        TestContext context = new TestContext();

        PantryItem chicken = createItem(
                "7", "Chicken", null);

        context.repository.save(chicken);

        context.interactor.updateStorageInfo(
                "7",
                StorageCondition.FREEZING,
                LocalDate.of(2026, 11, 10),
                ShelfLifeEstimate.DateBasis.STORAGE_START_DATE);

        ExpirationResult result = getOnlyResult(context);

        assertTrue(result.getExpirationDate().equals(
                        LocalDate.of(2027, 1, 9)),
                "Chicken should use storage start date + 60 days");

        assertTrue(context.repository.findById("7")
                        .getStorageStartDate()
                        .equals(LocalDate.of(2026, 11, 10)),
                "Storage start date should be saved");

        System.out.println("PASS: Storage start date");
    }

    private static void testInvalidStorageInformation() {

        TestContext context = new TestContext();

        PantryItem butter = createItem(
                "8", "Butter", null);

        context.repository.save(butter);

        // Wrong date basis: Butter requires purchase date.
        context.interactor.updateStorageInfo(
                "8",
                StorageCondition.REFRIGERATION,
                TODAY.minusDays(5),
                ShelfLifeEstimate.DateBasis.STORAGE_START_DATE);

        assertTrue(context.presenter.error != null,
                "Wrong date basis should produce an error");

        assertTrue(butter.getStorageCondition() == null,
                "Invalid update must not change storage condition");

        assertTrue(butter.getPurchaseDate() == null,
                "Invalid update must not save purchase date");

        System.out.println("PASS: Invalid storage information");
    }
}
