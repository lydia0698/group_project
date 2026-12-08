package view.threading;

import interface_adapter.common.UiExecutor;

import javax.swing.SwingUtilities;

public final class SwingUiExecutor implements UiExecutor {

    @Override
    public boolean isUiThread() {
        return SwingUtilities.isEventDispatchThread();
    }

    @Override
    public void execute(Runnable action) {
        if (isUiThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }
}
