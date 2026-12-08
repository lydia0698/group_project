package entity;

/**
 * Represents a shelf-life estimate for a pantry ingredient.
 *
 * <p>Stores the estimated number of days an ingredient can be kept and the reference date used to
 * calculate its expiration date.
 */
public class ShelfLifeEstimate {

  /**
   * Defines which reference date is used for calculating an ingredient's estimated expiration date.
   */
  public enum DateBasis {
    PURCHASE_DATE,
    STORAGE_START_DATE
  }

  private final int days;
  private final DateBasis dateBasis;

  /**
   * Creates a shelf-life estimate.
   *
   * @param days the estimated shelf life in days
   * @param dateBasis the reference date type used for the estimate
   */
  public ShelfLifeEstimate(int days, DateBasis dateBasis) {
    this.days = days;
    this.dateBasis = dateBasis;
  }

  public int getDays() {
    return days;
  }

  public DateBasis getDateBasis() {
    return dateBasis;
  }
}
