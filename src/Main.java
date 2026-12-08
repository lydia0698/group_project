import app.AppBuilder;
import javax.swing.SwingUtilities;
import view.MainFrame;
import view.theme.UITheme;

/** Launches the Smart Kitchen Assistant. */
public class Main {

  /**
   * Starts the application on the Swing event dispatch thread.
   *
   * @param args Command-line arguments.
   */
  public static void main(String[] args) {

    SwingUtilities.invokeLater(() -> {

      UITheme.install();

      MainFrame mainFrame = AppBuilder.build();

      mainFrame.setVisible(true);

    });
  }
}
