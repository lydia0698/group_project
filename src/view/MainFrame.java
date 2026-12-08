
package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;
import view.components.Header;
import view.components.Sidebar;
import view.theme.UITheme;

/** Displays the main window and switches between feature panels. */
public class MainFrame extends JFrame {

  private final CardLayout cardLayout = new CardLayout();
  private final JPanel contentPanel = new JPanel(cardLayout);
  private final Sidebar sidebar;

  /**
   * Creates the main window with the pantry panel.
   *
   * @param pantryView The pantry panel to display.
   */
  public MainFrame(ManagePantryView pantryView) {
    setTitle("Smart Kitchen Assistant");
    setSize(UITheme.WINDOW_WIDTH, UITheme.WINDOW_HEIGHT);
    setMinimumSize(new Dimension(900, 600));
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLocationRelativeTo(null);
    setLayout(new BorderLayout());

    sidebar = new Sidebar(this::showPage);
    contentPanel.setBackground(UITheme.PAGE_BG);
    contentPanel.add(pantryView, Sidebar.PANTRY);

    add(new Header(), BorderLayout.NORTH);
    add(sidebar, BorderLayout.WEST);
    add(contentPanel, BorderLayout.CENTER);
  }

  /**
   * Registers the recipes panel.
   *
   * @param recipesView The recipes panel to display.
   */
  public void addRecipesTab(JPanel recipesView) {
    contentPanel.add(recipesView, Sidebar.RECIPES);
  }

  /**
   * Registers the shopping list panel.
   *
   * @param shoppingListView The shopping list panel to display.
   */
  public void addShoppingListTab(JPanel shoppingListView) {
    contentPanel.add(shoppingListView, Sidebar.SHOPPING_LIST);
  }

  /**
   * Registers the expiration panel.
   *
   * @param expirationView The expiration panel to display.
   */
  public void addExpirationTab(JPanel expirationView) {
    contentPanel.add(expirationView, Sidebar.EXPIRATION);
  }

  private void showPage(String pageId) {
    cardLayout.show(contentPanel, pageId);
    sidebar.select(pageId);
  }
}
