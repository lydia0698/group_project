package use_case.track_expiration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Contains the results of an expiration check. */
public class TrackExpirationOutputData {
  private final List<ExpirationResult> results;

  /** Creates output data for the given expiration results. */
  public TrackExpirationOutputData(List<ExpirationResult> results) {

    this.results = Collections.unmodifiableList(new ArrayList<>(results));
  }

  public List<ExpirationResult> getResults() {
    return results;
  }
}
