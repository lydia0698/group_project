package use_case.track_expiration;

import entity.ShelfLifeEstimate;
import entity.StorageCondition;
import java.util.Optional;
import java.util.OptionalInt;

/** Provides shelf-life guidance for ingredients by storage condition. */
public interface ShelfLifeDataAccessInterface {

  /** Looks up a shelf-life estimate and its reference date type. */
  Optional<ShelfLifeEstimate> getShelfLifeEstimate(
      String ingredientName, StorageCondition storageCondition);

  /** Looks up the estimated shelf life in days. */
  OptionalInt getShelfLifeDays(String ingredientName, StorageCondition storageCondition);
}
