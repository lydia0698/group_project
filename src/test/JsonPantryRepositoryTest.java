package test;

import data_access.JsonPantryRepository;
import entity.PantryItem;
import entity.StorageCondition;
import use_case.pantry.PantryRepository;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

public final class JsonPantryRepositoryTest {

    private JsonPantryRepositoryTest() {
    }

    public static void main(String[] args) throws Exception {
        Path testDirectory = Files.createTempDirectory(
                "smart-kitchen-pantry-test-");
        Path pantryFile = testDirectory.resolve("pantry.json");

        try {
            PantryItem original = createItem("item-1", "Milk", "500");
            PantryRepository firstRun =
                    new JsonPantryRepository(pantryFile);
            firstRun.save(original);

            PantryRepository restarted =
                    new JsonPantryRepository(pantryFile);
            PantryItem loaded = restarted.findById("item-1");
            expect(loaded != null, "Saved item should reload");
            expect("Milk".equals(loaded.getName()), "Name should persist");
            expect(new BigDecimal("500").compareTo(
                    loaded.getQuantity()) == 0, "Quantity should persist");
            expect("ml".equals(loaded.getUnit()), "Unit should persist");
            expect(StorageCondition.REFRIGERATION
                    == loaded.getStorageCondition(),
                    "Storage condition should persist");
            expect(LocalDate.of(2026, 12, 1)
                    .equals(loaded.getPurchaseDate()),
                    "Purchase date should persist");
            expect(LocalDate.of(2026, 12, 1)
                    .equals(loaded.getStorageStartDate()),
                    "Storage start date should persist");

            PantryItem updated = createItem("item-1", "Milk", "1000");
            restarted.save(updated);
            PantryRepository afterUpdate =
                    new JsonPantryRepository(pantryFile);
            expect(new BigDecimal("1000").compareTo(
                    afterUpdate.findById("item-1").getQuantity()) == 0,
                    "Updated quantity should reload");

            afterUpdate.deleteById("item-1");
            PantryRepository afterDelete =
                    new JsonPantryRepository(pantryFile);
            expect(afterDelete.findAll().isEmpty(),
                    "Deleted item should stay deleted after restart");

            System.out.println("PASS: JSON pantry persistence");
        } finally {
            Files.deleteIfExists(pantryFile);
            Files.deleteIfExists(testDirectory);
        }
    }

    private static PantryItem createItem(String id,
                                         String name,
                                         String quantity) {
        PantryItem item = new PantryItem(
                id,
                name,
                new BigDecimal(quantity),
                "ml",
                null);
        item.setStorageCondition(StorageCondition.REFRIGERATION);
        item.setPurchaseDate(LocalDate.of(2026, 12, 1));
        item.setStorageStartDate(LocalDate.of(2026, 12, 1));
        return item;
    }

    private static void expect(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
