
package interface_adapter.manage_pantry;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

/** View model containing pantry entries and status messages for the pantry view. */
public class ManagePantryViewModel {

  private List<PantryEntryState> items = new ArrayList<>();
  private String message = "";
  private String errorMessage = "";

  private final PropertyChangeSupport support =
      new PropertyChangeSupport(this);

  /** Returns a snapshot of the pantry entries. */
  public List<PantryEntryState> getItems() {
    return List.copyOf(items);
  }

  /** Returns the current success message. */
  public String getMessage() {
    return message;
  }

  /** Returns the current error message. */
  public String getErrorMessage() {
    return errorMessage;
  }

  /** Replaces the pantry entries and notifies listeners. */
  public void setItems(List<PantryEntryState> items) {
    this.items = new ArrayList<>(items);
    support.firePropertyChange("items", null, this.items);
  }

  /** Sets the success message and notifies listeners. */
  public void setMessage(String message) {
    this.message = message;
    support.firePropertyChange("message", null, message);
  }

  /** Sets the error message and notifies listeners. */
  public void setErrorMessage(String errorMessage) {
    this.errorMessage = errorMessage;
    support.firePropertyChange(
        "errorMessage", null, errorMessage);
  }

  /** Registers a listener for view model property changes. */
  public void addPropertyChangeListener(
      PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }

  /** Unregisters a listener from view model property changes. */
  public void removePropertyChangeListener(
      PropertyChangeListener listener) {
    support.removePropertyChangeListener(listener);
  }
}
