package interface_adapter.manage_pantry;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import use_case.manage_pantry.ManagePantryInputBoundary;
import use_case.manage_pantry.ManagePantryInputData;

/** Coordinates pantry view actions with the pantry use case. */
public class ManagePantryController {

  private static final Pattern QUANTITY_PATTERN =
      Pattern.compile("^(\\d+(?:\\.\\d+)?)\\s*([a-zA-Z]*)$");

  private final ManagePantryInputBoundary interactor;

  /** Creates a controller using the given pantry use case. */
  public ManagePantryController(ManagePantryInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Adds a pantry item with an optional expiration date. */
  public void addItem(
      String name, String quantityText, LocalDate expirationDate) {
    String id = UUID.randomUUID().toString();

    ManagePantryInputData inputData = createInputData(
        id, name, quantityText, expirationDate);

    interactor.addItem(inputData);
  }

  /** Adds a pantry item with storage and purchase information. */
  public void addItem(
      String name,
      String quantityText,
      String storageCondition,
      LocalDate purchaseDate) {
    if (purchaseDate == null) {
      throw new IllegalArgumentException("Purchase date is required.");
    }

    String id = UUID.randomUUID().toString();

    // Reuse the existing quantity parser.
    ManagePantryInputData basic = createInputData(
        id, name, quantityText, null);

    ManagePantryInputData input = new ManagePantryInputData(
        id,
        basic.getName(),
        basic.getQuantity(),
        basic.getUnit(),
        null,
        storageCondition,
        purchaseDate,
        purchaseDate);

    interactor.addItem(input);
  }

  /** Updates a pantry item with an optional expiration date. */
  public void updateItem(
      String id, String name, String quantityText, LocalDate expirationDate) {
    ManagePantryInputData inputData = createInputData(
        id, name, quantityText, expirationDate);

    interactor.updateItem(inputData);
  }

  /** Updates a pantry item with storage and purchase information. */
  public void updateItem(
      String id,
      String name,
      String quantityText,
      String storageCondition,
      LocalDate purchaseDate) {
    if (purchaseDate == null) {
      throw new IllegalArgumentException("Purchase date is required.");
    }

    ManagePantryInputData basic = createInputData(
        id, name, quantityText, null);

    ManagePantryInputData input = new ManagePantryInputData(
        id,
        basic.getName(),
        basic.getQuantity(),
        basic.getUnit(),
        null,
        storageCondition,
        purchaseDate,
        purchaseDate);

    interactor.updateItem(input);
  }

  private ManagePantryInputData createInputData(
      String id, String name, String quantityText, LocalDate expirationDate) {
    Matcher matcher = QUANTITY_PATTERN.matcher(quantityText.trim());

    if (!matcher.matches()) {
      throw new IllegalArgumentException(
          "Invalid quantity. Examples: 500ml, 200g, 1kg, 3");
    }

    BigDecimal quantity = new BigDecimal(matcher.group(1));

    String unit = matcher.group(2).toLowerCase(Locale.ROOT);

    if (unit.isEmpty()) {
      unit = "pcs";
    }

    return new ManagePantryInputData(id, name, quantity, unit, expirationDate);
  }

  /** Removes a pantry item by its identifier. */
  public void removeItem(String itemId) {
    interactor.removeItem(itemId);
  }

  /** Requests the current pantry item list. */
  public void listItems() {
    interactor.listItems();
  }
}
