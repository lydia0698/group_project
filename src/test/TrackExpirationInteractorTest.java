package test;

import data_access.InMemoryPantryRepository;
import use_case.track_expiration.ExpirationResult;
import entity.PantryItem;
import entity.ShelfLifeEstimate;
import entity.StorageCondition;
import use_case.track_expiration.ShelfLifeDataAccessInterface;
import use_case.track_expiration.TrackExpirationInteractor;
import use_case.track_expiration.TrackExpirationOutputBoundary;
import use_case.track_expiration.TrackExpirationOutputData;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Tests for UC4: Track Ingredient Expiration Dates.
 */
public class TrackExpirationInteractorTest {

    private static final LocalDate TODAY = LocalDate.now();

    private static final Clock CLOCK =
            Clock.fixed(
                    Instant.parse("2026-11-26T12:00:00Z"),
                    ZoneOffset.UTC);

    /**
     * Runs all UC4 tests.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        testEnteredExpiration();
        testExpired();
        testExpiringSoon();
        testSafe();
        testUnknown();
        testPurchaseDate();
        testStorageStartDate();
        testInvalidStorageInformation();

        testUpdateUnknownExpirationDate();
        testRejectNullExpirationDate();
        testRejectReplacingExistingExpirationDate();
        testRejectOverridingFoodKeeperEstimate();
        testUpdateExpirationDateUnknownItem();

        testDeleteExpiredIngredient();
        testDeleteEstimatedExpiredIngredient();
        testRejectDeletingSafeIngredient();
        testRejectDeletingExpiringSoonIngredient();
        testRejectDeletingIngredientExpiringToday();
        testRejectDeletingUnknownIngredient();
        testDeleteUnknownItem();
        testDeleteBlankItemId();
        testDeletionRefreshesResults();

        System.out.println("All UC4 tests passed!");
    }

    private static PantryItem createItem(
            String id,
            String name,
            LocalDate expirationDate) {

        return new PantryItem(
                id,
                name,
                BigDecimal.ONE,
                "pcs",
                expirationDate);
    }

    /**
     * Fake presenter for capturing output and errors.
     */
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

    /**
     * Fake FoodKeeper gateway with predictable shelf-life data.
     */
    private static class FakeFoodKeeper
            implements ShelfLifeDataAccessInterface {

        @Override
        public Optional<ShelfLifeEstimate> getShelfLifeEstimate(
                String name,
                StorageCondition condition) {

            if ("Butter".equals(name)
                    && condition == StorageCondition.REFRIGERATION) {

                return Optional.of(new ShelfLifeEstimate(
                        30,
                        ShelfLifeEstimate.DateBasis.PURCHASE_DATE));
            }

            if ("Chicken".equals(name)
                    && condition == StorageCondition.FREEZING) {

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

    /**
     * Creates fresh dependencies for each test.
     */
    private static class TestContext {

        private final InMemoryPantryRepository repository =
                new InMemoryPantryRepository();

        private final TestPresenter presenter =
                new TestPresenter();

        private final TrackExpirationInteractor interactor =
                new TrackExpirationInteractor(
                        repository,
                        presenter,
                        new FakeFoodKeeper());
    }

    private static void assertTrue(
            boolean condition,
            String message) {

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

    // ---------------------------------------------------------
    // Original expiration tests
    // ---------------------------------------------------------

    private static void testEnteredExpiration() {
        TestContext context = new TestContext();

        PantryItem item = createItem(
                "1", "Butter", TODAY.plusDays(5));

        item.setStorageCondition(StorageCondition.REFRIGERATION);
        item.setPurchaseDate(TODAY.minusDays(20));

        context.repository.save(item);
        context.interactor.checkExpiration();

        ExpirationResult result = getOnlyResult(context);

        assertTrue(result.getExpirationDate()
                        .equals(TODAY.plusDays(5)),
                "Entered date should take priority");

        assertTrue(!result.isEstimated(),
                "Entered date must not be estimated");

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
                "Unknown expiration date should be null");

        System.out.println("PASS: Unknown");
    }

    private static void testPurchaseDate() {
        TestContext context = new TestContext();

        PantryItem butter = createItem("6", "Butter", null);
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

        PantryItem chicken = createItem("7", "Chicken", null);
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

        PantryItem butter = createItem("8", "Butter", null);
        context.repository.save(butter);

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

    // ---------------------------------------------------------
    // New tests: Edit expiration dates
    // ---------------------------------------------------------

    private static void testUpdateUnknownExpirationDate() {
        TestContext context = new TestContext();

        context.repository.save(createItem("9", "Tomato", null));

        LocalDate enteredDate = TODAY.plusDays(7);

        context.interactor.updateExpirationDate("9", enteredDate);

        assertTrue(context.presenter.error == null,
                "Manual date entry should not report an error");

        assertTrue(enteredDate.equals(
                        context.repository.findById("9")
                                .getExpirationDate()),
                "Manually entered date should be saved");

        ExpirationResult result = getOnlyResult(context);

        assertTrue(enteredDate.equals(result.getExpirationDate()),
                "Refreshed result should use the entered date");

        assertTrue(!result.isEstimated(),
                "Manually entered date must not be estimated");

        assertTrue(result.getStatus()
                        == ExpirationResult.Status.SAFE,
                "A date seven days away should be safe");

        System.out.println(
                "PASS: Set manual expiration date and refresh");
    }

    private static void testRejectNullExpirationDate() {
        TestContext context = new TestContext();

        context.repository.save(createItem("10", "Tomato", null));

        context.interactor.updateExpirationDate("10", null);

        assertTrue(context.presenter.error != null,
                "Null expiration date should produce an error");

        assertTrue(context.repository.findById("10")
                        .getExpirationDate() == null,
                "Invalid input must not modify the ingredient");

        System.out.println("PASS: Reject missing manual date");
    }

    private static void testRejectReplacingExistingExpirationDate() {
        TestContext context = new TestContext();

        LocalDate existingDate = TODAY.plusDays(8);

        context.repository.save(createItem(
                "11", "Apple", existingDate));

        context.interactor.updateExpirationDate(
                "11", TODAY.minusDays(1));

        assertTrue(context.presenter.error != null,
                "Replacing an existing date should report an error");

        assertTrue(existingDate.equals(
                        context.repository.findById("11")
                                .getExpirationDate()),
                "Existing expiration date must remain unchanged");

        System.out.println("PASS: Reject replacing existing date");
    }

    private static void testRejectOverridingFoodKeeperEstimate() {
        TestContext context = new TestContext();

        PantryItem butter = createItem("12", "Butter", null);
        butter.setStorageCondition(StorageCondition.REFRIGERATION);
        butter.setPurchaseDate(TODAY.minusDays(5));

        context.repository.save(butter);

        context.interactor.updateExpirationDate(
                "12", TODAY.plusDays(10));

        assertTrue(context.presenter.error != null,
                "FoodKeeper-estimated item should reject manual override");

        assertTrue(context.repository.findById("12")
                        .getExpirationDate() == null,
                "Rejected manual date must not be stored");

        System.out.println(
                "PASS: Reject overriding FoodKeeper estimate");
    }

    private static void testUpdateExpirationDateUnknownItem() {
        TestContext context = new TestContext();

        context.interactor.updateExpirationDate(
                "missing", TODAY);

        assertTrue(context.presenter.error != null,
                "Unknown ingredient ID should report an error");

        assertTrue(context.repository.findAll().isEmpty(),
                "Unknown ID must not create an ingredient");

        System.out.println("PASS: Reject editing unknown item");
    }

    // ---------------------------------------------------------
    // New tests: Delete expired ingredients
    // ---------------------------------------------------------

    private static void testDeleteExpiredIngredient() {
        TestContext context = new TestContext();

        context.repository.save(createItem(
                "13", "Milk", TODAY.minusDays(1)));

        context.interactor.deleteExpiredIngredient("13");

        assertTrue(context.presenter.error == null,
                "Deleting an expired ingredient should succeed");

        assertTrue(context.repository.findById("13") == null,
                "Expired ingredient must be removed");

        assertTrue(context.presenter.output != null
                        && context.presenter.output.getResults().isEmpty(),
                "Deletion should publish an empty result list");

        System.out.println("PASS: Delete expired ingredient");
    }

    private static void testDeleteEstimatedExpiredIngredient() {
        TestContext context = new TestContext();

        PantryItem butter = createItem("14", "Butter", null);
        butter.setStorageCondition(StorageCondition.REFRIGERATION);
        butter.setPurchaseDate(TODAY.minusDays(35));

        context.repository.save(butter);

        context.interactor.checkExpiration();

        assertTrue(getOnlyResult(context).getStatus()
                        == ExpirationResult.Status.EXPIRED,
                "Butter should be expired according to FoodKeeper");

        context.interactor.deleteExpiredIngredient("14");

        assertTrue(context.presenter.error == null,
                "Estimated expired ingredient should be deletable");

        assertTrue(context.repository.findById("14") == null,
                "Estimated expired ingredient must be removed");

        System.out.println(
                "PASS: Delete estimated expired ingredient");
    }

    private static void testRejectDeletingSafeIngredient() {
        TestContext context = new TestContext();

        context.repository.save(createItem(
                "15", "Apple", TODAY.plusDays(10)));

        context.interactor.deleteExpiredIngredient("15");

        assertTrue(context.presenter.error != null,
                "Deleting a safe ingredient should report an error");

        assertTrue(context.repository.findById("15") != null,
                "Safe ingredient must remain in the repository");

        System.out.println(
                "PASS: Reject deletion of safe ingredient");
    }

    private static void testRejectDeletingExpiringSoonIngredient() {
        TestContext context = new TestContext();

        context.repository.save(createItem(
                "16", "Apple", TODAY.plusDays(2)));

        context.interactor.deleteExpiredIngredient("16");

        assertTrue(context.presenter.error != null,
                "Expiring-soon ingredient must not be deleted");

        assertTrue(context.repository.findById("16") != null,
                "Expiring-soon ingredient must remain");

        System.out.println(
                "PASS: Reject deletion of expiring-soon ingredient");
    }

    private static void testRejectDeletingIngredientExpiringToday() {
        TestContext context = new TestContext();

        context.repository.save(createItem(
                "17", "Apple", TODAY));

        context.interactor.deleteExpiredIngredient("17");

        assertTrue(context.presenter.error != null,
                "Expiration today is not already expired");

        assertTrue(context.repository.findById("17") != null,
                "Ingredient expiring today must remain");

        System.out.println(
                "PASS: Reject deletion of ingredient expiring today");
    }

    private static void testRejectDeletingUnknownIngredient() {
        TestContext context = new TestContext();

        context.repository.save(createItem(
                "18", "Tomato", null));

        context.interactor.deleteExpiredIngredient("18");

        assertTrue(context.presenter.error != null,
                "Unknown expiration date should not permit deletion");

        assertTrue(context.repository.findById("18") != null,
                "Unknown-date ingredient must remain");

        System.out.println(
                "PASS: Reject deletion of unknown-date ingredient");
    }

    private static void testDeleteUnknownItem() {
        TestContext context = new TestContext();

        context.interactor.deleteExpiredIngredient("missing");

        assertTrue(context.presenter.error != null,
                "Unknown ID should produce an error");

        assertTrue(context.repository.findAll().isEmpty(),
                "Unknown ID must not modify the repository");

        System.out.println("PASS: Reject deletion of unknown item");
    }

    private static void testDeleteBlankItemId() {
        TestContext context = new TestContext();

        context.interactor.deleteExpiredIngredient("  ");

        assertTrue(context.presenter.error != null,
                "Blank ID should produce an error");

        System.out.println("PASS: Reject blank deletion ID");
    }

    // ---------------------------------------------------------
    // New test: Refresh after deletion
    // ---------------------------------------------------------

    private static void testDeletionRefreshesResults() {
        TestContext context = new TestContext();

        context.repository.save(createItem(
                "19", "Expired Milk", TODAY.minusDays(4)));

        context.repository.save(createItem(
                "20", "Fresh Apple", TODAY.plusDays(10)));

        context.interactor.checkExpiration();

        assertTrue(context.presenter.output.getResults().size() == 2,
                "Initial check should show two ingredients");

        // Clear the captured output to verify a new result is sent.
        context.presenter.output = null;

        context.interactor.deleteExpiredIngredient("19");

        assertTrue(context.presenter.error == null,
                "Successful deletion should not report an error");

        assertTrue(context.presenter.output != null,
                "Deletion must publish refreshed results");

        assertTrue(context.presenter.output.getResults().size() == 1,
                "Only one ingredient should remain");

        ExpirationResult remaining =
                context.presenter.output.getResults().get(0);

        assertTrue("20".equals(remaining.getItem().getId()),
                "Remaining ingredient should be Fresh Apple");

        assertTrue(remaining.getStatus()
                        == ExpirationResult.Status.SAFE,
                "Remaining ingredient should retain SAFE status");

        assertTrue(context.repository.findById("19") == null,
                "Deleted ingredient must be removed from storage");

        System.out.println("PASS: Deletion refreshes results");
    }
}