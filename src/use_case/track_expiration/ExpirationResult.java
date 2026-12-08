package use_case.track_expiration;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Plain output values for one ingredient's expiration check.
 * Does not expose a PantryItem entity to the presenter or view.
 */
public class ExpirationResult {

  /**
   * Represents the expiration status of an ingredient.
   */
  public enum Status {
    EXPIRED,
    EXPIRING_SOON,
    SAFE,
    UNKNOWN
  }

  private final String itemId;
  private final String itemName;
  private final BigDecimal quantity;
  private final String unit;
  private final LocalDate expirationDate;
  private final boolean estimated;
  private final Status status;

  /**
   * Creates an expiration result for a pantry ingredient.
   *
   * @param itemId the identifier of the ingredient
   * @param itemName the name of the ingredient
   * @param quantity the quantity of the ingredient
   * @param unit the unit of the quantity
   * @param expirationDate the expiration date, or null if unknown
   * @param estimated whether the expiration date was estimated
   * @param status the expiration status of the ingredient
   */
  public ExpirationResult(
      String itemId,
      String itemName,
      BigDecimal quantity,
      String unit,
      LocalDate expirationDate,
      boolean estimated,
      Status status) {

    this.itemId = itemId;
    this.itemName = itemName;
    this.quantity = quantity;
    this.unit = unit;
    this.expirationDate = expirationDate;
    this.estimated = estimated;
    this.status = status;
  }

  public String getItemId() {
    return itemId;
  }

  public String getItemName() {
    return itemName;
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

  public boolean isEstimated() {
    return estimated;
  }

  public Status getStatus() {
    return status;
  }
}
