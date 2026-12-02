package view;

import entity.RecipeSummary;

import javax.swing.*;
import java.awt.*;

public class RecipeCard extends JPanel {

    public RecipeCard(RecipeSummary recipe, Runnable onSelect) {

        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);

        setBorder(BorderFactory.createCompoundBorder(
                new com.formdev.flatlaf.ui.FlatLineBorder(
                        new Insets(0, 0, 0, 0),
                        new Color(0xDCE5DB), 1, 20),
                BorderFactory.createEmptyBorder(
                        12, 12, 12, 12)));

        setPreferredSize(new Dimension(240, 270));

        JLabel imageLabel = new JLabel();
        imageLabel.setPreferredSize(new Dimension(210, 150));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setOpaque(true);
        imageLabel.setBackground(new Color(0xEDF1E9));
        imageLabel.setForeground(new Color(0x65766A));

        RecipeImageLoader.loadImage(
                recipe.getImageUrl(), imageLabel, 210, 150);

        JLabel nameLabel = new JLabel(recipe.getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        nameLabel.setForeground(new Color(0x244B3B));
        nameLabel.setToolTipText(recipe.getName());

        JButton viewButton = new JButton("View Recipe");
        viewButton.setBackground(new Color(0xEDF1E9));
        viewButton.setForeground(new Color(0x244B3B));
        viewButton.setFont(new Font("Arial", Font.BOLD, 13));
        viewButton.setPreferredSize(new Dimension(200, 36));

        viewButton.addActionListener(event -> onSelect.run());

        add(imageLabel, BorderLayout.NORTH);
        add(nameLabel, BorderLayout.CENTER);
        add(viewButton, BorderLayout.SOUTH);
    }
}