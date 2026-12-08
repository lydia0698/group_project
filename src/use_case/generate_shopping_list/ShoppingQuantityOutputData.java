package use_case.generate_shopping_list;

import java.math.BigDecimal;
import java.util.Objects;

/** Raw quantity values returned by the use case. Does not expose an IngredientQuantity entity. */
public final class ShoppingQuantityOutputData {

  private final BigDecimal amount;
  private final String unit;

  /** Creates an instance with the supplied dependencies or result values. */
  public ShoppingQuantityOutputData(BigDecimal amount, String unit) {

    this.amount = Objects.requireNonNull(amount);
    this.unit = Objects.requireNonNull(unit);
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public String getUnit() {
    return unit;
  }
}
