package view;

import interface_adapter.search_recipes.SearchRecipesViewModel.RecipeSummaryDisplay;
import view.components.RoundedPanel;
import view.theme.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class RecipeCard extends RoundedPanel {

    public RecipeCard(RecipeSummaryDisplay recipe, Runnable onSelect) {

        super(20, UITheme.CARD_BG);

        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(
                10, 10, 14, 10));
        setPreferredSize(new Dimension(260, 290));

        JLabel imageLabel = new CoverImageLabel();
        imageLabel.setPreferredSize(new Dimension(240, 180));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setForeground(UITheme.TEXT_SECONDARY);
        imageLabel.setFont(UITheme.SMALL_FONT);

        RecipeImageLoader.loadImage(
                recipe.imageUrl(), imageLabel, 0, 0);

        JTextArea nameLabel = new JTextArea(recipe.name());

        nameLabel.setFont(UITheme.BUTTON_FONT);
        nameLabel.setForeground(UITheme.TEXT_PRIMARY);
        nameLabel.setEditable(false);
        nameLabel.setFocusable(false);
        nameLabel.setLineWrap(true);
        nameLabel.setWrapStyleWord(true);
        nameLabel.setOpaque(false);
        nameLabel.setRows(2);
        nameLabel.setToolTipText(recipe.name());

        JButton viewButton = new JButton("View Recipe  \u2192");

        viewButton.setFont(UITheme.BUTTON_FONT);
        viewButton.setForeground(UITheme.PRIMARY);
        viewButton.setBackground(UITheme.SIDEBAR_BG);
        viewButton.setPreferredSize(new Dimension(200, 38));
        viewButton.setFocusPainted(false);
        viewButton.setBorderPainted(false);

        viewButton.setCursor(Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR));

        viewButton.putClientProperty(
                "JButton.buttonType", "roundRect");

        viewButton.addActionListener(e -> onSelect.run());

        add(imageLabel, BorderLayout.NORTH);
        add(nameLabel, BorderLayout.CENTER);
        add(viewButton, BorderLayout.SOUTH);
    }

    private static class CoverImageLabel extends JLabel {

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            try {
                int w = getWidth();
                int h = getHeight();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                g2.clip(new RoundRectangle2D.Double(
                        0, 0, w, h, 18, 18));

                g2.setColor(UITheme.SIDEBAR_BG);
                g2.fillRect(0, 0, w, h);

                if (getIcon() instanceof ImageIcon icon
                        && icon.getIconWidth() > 0
                        && icon.getIconHeight() > 0) {

                    double scale = Math.max(
                            (double) w / icon.getIconWidth(),
                            (double) h / icon.getIconHeight());

                    int imageWidth = (int) Math.ceil(
                            icon.getIconWidth() * scale);
                    int imageHeight = (int) Math.ceil(
                            icon.getIconHeight() * scale);

                    g2.drawImage(
                            icon.getImage(),
                            (w - imageWidth) / 2,
                            (h - imageHeight) / 2,
                            imageWidth,
                            imageHeight,
                            this);

                } else {
                    super.paintComponent(g2);
                }

            } finally {
                g2.dispose();
            }
        }
    }
}
