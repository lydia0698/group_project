import app.AppBuilder;
import view.MainFrame;
import view.theme.UITheme;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            UITheme.install();

            MainFrame mainFrame = AppBuilder.build();

            mainFrame.setVisible(true);

        });
    }
}
