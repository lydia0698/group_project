package interface_adapter.common;

/** Runs updates on the UI thread without depending on a UI framework. */
public interface UiExecutor {

  /** Returns whether the caller is running on the UI thread. */
  boolean isUiThread();

  /** Schedules the supplied update for execution on the UI thread. */
  void execute(Runnable action);
}
