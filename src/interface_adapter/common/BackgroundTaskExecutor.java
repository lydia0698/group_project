package interface_adapter.common;

import java.util.function.Consumer;

public interface BackgroundTaskExecutor {

    /**
     * Runs the task in the background.
     * Delivers failures on the UI thread.
     */
    void execute(
            Runnable task,
            Consumer<Throwable> onFailure);
}
