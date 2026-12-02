package view.components;

import view.theme.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;

/** Consistent title and optional subtitle for a use-case page. */
public class PageHeader extends JPanel {

    public PageHeader(String title, String subtitle) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UITheme.TITLE_FONT);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(titleLabel);

        if (subtitle != null && !subtitle.isBlank()) {
            add(Box.createVerticalStrut(6));
            JLabel subtitleLabel = new JLabel(subtitle);
            subtitleLabel.setFont(UITheme.BODY_FONT);
            subtitleLabel.setForeground(UITheme.TEXT_SECONDARY);
            subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(subtitleLabel);
        }
    }
}
