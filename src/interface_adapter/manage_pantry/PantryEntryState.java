package interface_adapter.manage_pantry;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Immutable pantry values prepared for display by the presenter. */
public final class PantryEntryState {

    private final String id;
    private final String name;
    private final BigDecimal quantity;
    private final String unit;
    private final LocalDate expirationDate;
    private final String storageCondition;
    private final LocalDate purchaseDate;
    private final LocalDate storageStartDate;

    public PantryEntryState(
            String id,
            String name,
            BigDecimal quantity,
            String unit,
            LocalDate expirationDate,
            String storageCondition,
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

    public String getStorageCondition() {
        return storageCondition;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public LocalDate getStorageStartDate() {
        return storageStartDate;
    }
}
