package use_case.track_expiration;

/** Receives the results and errors of expiration tracking. */
public interface TrackExpirationOutputBoundary {
  /** Presents the current expiration results. */
  void presentExpirationResults(TrackExpirationOutputData outputData);

  /** Presents an expiration tracking error. */
  void presentError(String message);
}
