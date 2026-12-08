package interface_adapter.common;

import java.util.function.Consumer;

/** Runs background tasks and delivers failures on the UI thread. */
public interface BackgroundTaskExecutor {

  /** Runs the task in the background. Delivers failures on the UI thread. */
  void execute(Runnable task, Consumer<Throwable> onFailure);
}
