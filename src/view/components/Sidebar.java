package view.components;

import view.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.ActionListener;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Sidebar navigation for the application's four use-case views. */
public final class Sidebar extends JPanel {

    public static final String PANTRY = "pantry";
    public static final String RECIPES = "recipes";
    public static final String SHOPPING_LIST = "shoppingList";
    public static final String EXPIRATION = "expiration";

    private static final int NAVIGATION_HEIGHT = 48;

    private final Map<String, JButton> navigationButtons = new LinkedHashMap<>();

    public Sidebar(Consumer<String> navigationHandler) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(UITheme.SIDEBAR_BG);
        setPreferredSize(new Dimension(UITheme.SIDEBAR_WIDTH, 0));
        setBorder(BorderFactory.createEmptyBorder(
                UITheme.PAGE_PADDING,
                14,
                UITheme.PAGE_PADDING,
                14));

        addNavigationItem(PANTRY, "My Pantry", AppIcon.Type.PANTRY,
                navigationHandler);
        add(Box.createVerticalStrut(8));
        addNavigationItem(RECIPES, "Find Recipes", AppIcon.Type.SEARCH,
                navigationHandler);
        add(Box.createVerticalStrut(8));
        addNavigationItem(SHOPPING_LIST, "Shopping List", AppIcon.Type.SHOPPING_CART,
                navigationHandler);
        add(Box.createVerticalStrut(8));
        addNavigationItem(EXPIRATION, "Expiration Tracking", AppIcon.Type.CLOCK,
                navigationHandler);
        add(Box.createVerticalGlue());

        select(PANTRY);
    }

    public void select(String pageId) {
        navigationButtons.forEach((id, button) -> {
            boolean selected = id.equals(pageId);
            button.setBackground(selected ? UITheme.SELECTED_BG : UITheme.SIDEBAR_BG);
            button.setForeground(UITheme.TEXT_PRIMARY);
            button.putClientProperty("FlatLaf.style",
                    "arc: 12; borderWidth: 0; focusWidth: 0");
        });
    }

    private void addNavigationItem(String pageId,
                                   String label,
                                   AppIcon.Type iconType,
                                   Consumer<String> navigationHandler) {
        JButton button = new JButton(label,
                new AppIcon(iconType, UITheme.ICON_SIZE, UITheme.TEXT_PRIMARY));
        button.setFont(UITheme.BUTTON_FONT);
        button.setHorizontalAlignment(SwingConstants.LEADING);
        button.setIconTextGap(14);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, NAVIGATION_HEIGHT));
        button.setPreferredSize(new Dimension(
                UITheme.SIDEBAR_WIDTH - 28, NAVIGATION_HEIGHT));
        button.setMinimumSize(new Dimension(0, NAVIGATION_HEIGHT));
        button.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 12));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        ActionListener listener = event -> navigationHandler.accept(pageId);
        button.addActionListener(listener);
        navigationButtons.put(pageId, button);
        add(button);
    }
}
