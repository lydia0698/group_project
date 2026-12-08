package view.threading;

import interface_adapter.common.BackgroundTaskExecutor;
import interface_adapter.common.UiExecutor;

import javax.swing.SwingWorker;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public final class SwingBackgroundTaskExecutor
        implements BackgroundTaskExecutor {

    private final UiExecutor uiExecutor;

    public SwingBackgroundTaskExecutor(UiExecutor uiExecutor) {
        this.uiExecutor = Objects.requireNonNull(uiExecutor);
    }

    @Override
    public void execute(
            Runnable task,
            Consumer<Throwable> onFailure) {

        Objects.requireNonNull(task);
        Objects.requireNonNull(onFailure);

        SwingWorker<Void, Void> worker =
                new SwingWorker<Void, Void>() {

                    @Override
                    protected Void doInBackground() {
                        task.run();
                        return null;
                    }

                    @Override
                    protected void done() {
                        try {
                            get();
                        } catch (InterruptedException exception) {
                            Thread.currentThread().interrupt();
                            reportFailure(exception);
                        } catch (ExecutionException exception) {
                            reportFailure(exception.getCause());
                        } catch (java.util.concurrent.CancellationException exception) {
                            reportFailure(exception);
                        }
                    }

                    private void reportFailure(Throwable failure) {
                        uiExecutor.execute(
                                () -> onFailure.accept(failure));
                    }
                };

        worker.execute();
    }
}
