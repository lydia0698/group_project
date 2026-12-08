package interface_adapter.common;

/**
 * Runs updates on the UI thread without depending on a UI framework.
 */
public interface UiExecutor {

    boolean isUiThread();

    void execute(Runnable action);
}
