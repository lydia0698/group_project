package interface_adapter.track_expiration;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;
import use_case.track_expiration.ExpirationResult;

/** Stores expiration results and errors and publishes changes to listeners. */
public class TrackExpirationViewModel {
  private List<ExpirationResult> results = new ArrayList<>();

  private String errorMessage = "";

  private final PropertyChangeSupport support = new PropertyChangeSupport(this);

  public List<ExpirationResult> getResults() {
    return new ArrayList<>(results);
  }

  public String getErrorMessage() {
    return errorMessage;
  }

  /** Replaces the displayed expiration results and notifies listeners. */
  public void setResults(List<ExpirationResult> results) {
    this.results = new ArrayList<>(results);

    support.firePropertyChange("results", null, this.results);
  }

  /** Sets the expiration error message and notifies listeners. */
  public void setErrorMessage(String message) {
    this.errorMessage = message;

    support.firePropertyChange("errorMessage", null, message);
  }

  /** Registers a listener for changes to the expiration view model. */
  public void addPropertyChangeListener(PropertyChangeListener listener) {

    support.addPropertyChangeListener(listener);
  }
}
