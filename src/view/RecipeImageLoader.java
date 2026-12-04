package view;

import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.net.URLConnection;
import java.io.InputStream;

public class RecipeImageLoader {

    public static void loadImage(
            String imageUrl, JLabel label,
            int width, int height) {

        label.setText("Loading image...");
        label.setHorizontalAlignment(SwingConstants.CENTER);

        if (imageUrl == null || imageUrl.isBlank()) {
            label.setText("No image available");
            return;
        }

        new SwingWorker<ImageIcon, Void>() {

            @Override
            protected ImageIcon doInBackground() throws Exception {

                URLConnection connection =
                        URI.create(imageUrl).toURL().openConnection();

                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);

                try (InputStream input = connection.getInputStream()) {

                    BufferedImage image = ImageIO.read(input);

                    if (image == null) {
                        return null;
                    }

                    if (width <= 0 || height <= 0) {
                        return new ImageIcon(image);
                    }

                    Image scaled = image.getScaledInstance(
                            width, height, Image.SCALE_SMOOTH);

                    return new ImageIcon(scaled);
                }
            }

            @Override
            protected void done() {
                try {
                    ImageIcon icon = get();

                    if (icon != null) {
                        label.setText("");
                        label.setIcon(icon);
                    } else {
                        label.setText("Image unavailable");
                    }

                } catch (Exception exception) {
                    label.setText("Image unavailable");
                }
            }

        }.execute();
    }
}