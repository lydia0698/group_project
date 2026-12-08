package interface_adapter.track_expiration;

import use_case.track_expiration.TrackExpirationOutputBoundary;
import use_case.track_expiration.TrackExpirationOutputData;

/** Publishes expiration tracking results and errors to the view model. */
public class TrackExpirationPresenter implements TrackExpirationOutputBoundary {

  private final TrackExpirationViewModel viewModel;

  /** Creates a presenter that updates the given view model. */
  public TrackExpirationPresenter(TrackExpirationViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void presentExpirationResults(TrackExpirationOutputData outputData) {

    viewModel.setResults(outputData.getResults());
    viewModel.setErrorMessage("");
  }

  @Override
  public void presentError(String message) {
    viewModel.setErrorMessage(message);
  }
}
