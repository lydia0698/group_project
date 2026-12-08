package entity;

/**
 * Represents a shelf-life estimate for a pantry ingredient.
 *
 * <p>Stores the estimated number of days an ingredient can be kept
 * and the reference date used to calculate its expiration date.
 */
public class ShelfLifeEstimate {

  /**
   * Defines which reference date is used to calculate
   * an ingredient's estimated expiration date.
   */
  public enum DateBasis {
    PURCHASE_DATE,
    STORAGE_START_DATE
  }

  private final int days;
  private final DateBasis dateBasis;

  /**
   * Creates a shelf-life estimate with a specified duration and date basis.
   *
   * @param days the estimated shelf life in days, which must be positive
   * @param dateBasis the reference date type used for the estimate
   * @throws IllegalArgumentException if days is not positive
   *         or dateBasis is null
   */
  public ShelfLifeEstimate(int days, DateBasis dateBasis) {
    if (days <= 0 || dateBasis == null) {
      throw new IllegalArgumentException(
              "Invalid shelf-life estimate");
    }

    this.days = days;
    this.dateBasis = dateBasis;
  }

  /**
   * Returns the estimated shelf life in days.
   *
   * @return the number of days
   */
  public int getDays() {
    return days;
  }

  /**
   * Returns the reference date type for this estimate.
   *
   * @return the date basis
   */
  public DateBasis getDateBasis() {
    return dateBasis;
  }
}
