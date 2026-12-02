package view.theme;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;

public final class UITheme {

    private UITheme() {
    }

    // Colors
    public static final Color HEADER_BG = new Color(0x244B3B);
    public static final Color SIDEBAR_BG = new Color(0xEDF1E9);
    public static final Color PAGE_BG = new Color(0xF8F9F5);
    public static final Color PRIMARY = new Color(0x47775B);
    public static final Color SELECTED_BG = new Color(0xD3E3D5);
    public static final Color CARD_BG = Color.WHITE;

    public static final Color TEXT_PRIMARY = new Color(0x244B3B);
    public static final Color TEXT_SECONDARY = new Color(0x65766A);
    public static final Color BORDER = new Color(0xDCE5DB);

    public static final Color SUCCESS = new Color(0x47775B);
    public static final Color WARNING = new Color(0xD97706);
    public static final Color ERROR = new Color(0xC94C4C);

    // Window dimensions
    public static final int WINDOW_WIDTH = 1280;
    public static final int WINDOW_HEIGHT = 850;

    // Layout dimensions
    public static final int HEADER_HEIGHT = 70;
    public static final int SIDEBAR_WIDTH = 230;
    public static final int PAGE_PADDING = 24;
    public static final int COMPONENT_GAP = 16;

    // Component dimensions
    public static final int CARD_RADIUS = 16;
    public static final int BUTTON_RADIUS = 10;
    public static final int INPUT_HEIGHT = 42;
    public static final int TABLE_ROW_HEIGHT = 56;
    public static final int ICON_SIZE = 24;

    // Fonts
    public static final String FONT_FAMILY = "SansSerif";

    public static final Font TITLE_FONT =
            new Font(FONT_FAMILY, Font.BOLD, 28);

    public static final Font SECTION_FONT =
            new Font(FONT_FAMILY, Font.BOLD, 20);

    public static final Font BODY_FONT =
            new Font(FONT_FAMILY, Font.PLAIN, 15);

    public static final Font BUTTON_FONT =
            new Font(FONT_FAMILY, Font.BOLD, 14);

    public static final Font SMALL_FONT =
            new Font(FONT_FAMILY, Font.PLAIN, 13);

    /**
     * Installs FlatLaf and the shared application-wide component defaults.
     * This must be called before Swing components are created.
     */
    public static void install() {
        FlatLightLaf.setup();

        UIManager.put("Panel.background", PAGE_BG);
        UIManager.put("Label.foreground", TEXT_PRIMARY);

        UIManager.put("Button.background", PRIMARY);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.font", BUTTON_FONT);
        UIManager.put("Button.arc", BUTTON_RADIUS);

        UIManager.put("Component.arc", BUTTON_RADIUS);
        UIManager.put("TextComponent.arc", BUTTON_RADIUS);

        UIManager.put("TabbedPane.background", SIDEBAR_BG);
        UIManager.put("TabbedPane.selectedBackground", SELECTED_BG);
        UIManager.put("TabbedPane.underlineColor", PRIMARY);

        UIManager.put("Table.selectionBackground", SELECTED_BG);
        UIManager.put("Table.selectionForeground", TEXT_PRIMARY);
        UIManager.put("Table.rowHeight", TABLE_ROW_HEIGHT);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("TableHeader.background", SIDEBAR_BG);
        UIManager.put("TableHeader.foreground", TEXT_PRIMARY);

        UIManager.put("ScrollPane.border",
                UIManager.getBorder("TextField.border"));
    }
}
