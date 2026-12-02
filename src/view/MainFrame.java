
package view;

import view.components.Header;
import view.components.Sidebar;
import view.theme.UITheme;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Sidebar sidebar;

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

    public void addRecipesTab(JPanel recipesView) {
        contentPanel.add(recipesView, Sidebar.RECIPES);
    }

    public void addShoppingListTab(JPanel shoppingListView) {
        contentPanel.add(shoppingListView, Sidebar.SHOPPING_LIST);
    }

    public void addExpirationTab(JPanel expirationView) {
        contentPanel.add(expirationView, Sidebar.EXPIRATION);
    }

    private void showPage(String pageId) {
        cardLayout.show(contentPanel, pageId);
        sidebar.select(pageId);
    }
}
