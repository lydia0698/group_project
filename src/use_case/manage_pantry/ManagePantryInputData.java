package use_case.manage_pantry;

import entity.StorageCondition;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ManagePantryInputData {

    private final String id;
    private final String name;
    private final BigDecimal quantity;
    private final String unit;
    private final LocalDate expirationDate;
    private final StorageCondition storageCondition;
    private final LocalDate purchaseDate;
    private final LocalDate storageStartDate;

    // Original constructor: preserve compatibility.
    public ManagePantryInputData(
            String id,
            String name,
            BigDecimal quantity,
            String unit,
            LocalDate expirationDate) {

        this(id, name, quantity, unit,
                expirationDate, null, null, null);
    }

    // New constructor.
    public ManagePantryInputData(
            String id,
            String name,
            BigDecimal quantity,
            String unit,
            LocalDate expirationDate,
            StorageCondition storageCondition,
            LocalDate purchaseDate,
            LocalDate storageStartDate) {

        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.expirationDate = expirationDate;
        this.storageCondition = storageCondition;
        this.purchaseDate = purchaseDate;
        this.storageStartDate = storageStartDate;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public StorageCondition getStorageCondition() {
        return storageCondition;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public LocalDate getStorageStartDate() {
        return storageStartDate;
    }
}
