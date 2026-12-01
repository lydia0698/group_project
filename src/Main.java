import app.AppBuilder;
import view.MainFrame;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            FlatLightLaf.setup();

            UIManager.put("Panel.background", new Color(0xF8F9F5));
            UIManager.put("Button.background", new Color(0x47775B));
            UIManager.put("Button.foreground", Color.WHITE);
            UIManager.put("Button.arc", 16);
            UIManager.put("Component.arc", 12);
            UIManager.put("TextComponent.arc", 12);

            UIManager.put("TabbedPane.background", new Color(0xEDF1E9));
            UIManager.put("TabbedPane.selectedBackground", new Color(0xD3E3D5));
            UIManager.put("TabbedPane.underlineColor", new Color(0x47775B));

            UIManager.put("Table.selectionBackground", new Color(0xD3E3D5));
            UIManager.put("Table.selectionForeground", new Color(0x244B3B));
            UIManager.put("Table.rowHeight", 36);

            MainFrame mainFrame = AppBuilder.build();

            mainFrame.setVisible(true);

        });
    }
}