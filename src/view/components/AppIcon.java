package view.components;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Small dependency-free line icons used by the application UI.
 * Icons are drawn at runtime so they remain sharp at different display scales.
 */
public final class AppIcon implements Icon {

    public enum Type {
        CHEF_HAT,
        PANTRY,
        SEARCH,
        SHOPPING_CART,
        CLOCK,
        REFRESH,
        EDIT,
        DELETE,
        APPLE,
        BANANA,
        VEGETABLE,
        MEAT,
        FISH,
        DAIRY,
        EGG,
        BREAD,
        GRAIN,
        SEASONING,
        DRINK,
        PACKAGE,
        REFRIGERATOR,
        SNOWFLAKE
    }

    private final Type type;
    private final int size;
    private final Color color;

    public AppIcon(Type type, int size, Color color) {
        if (type == null || color == null || size <= 0) {
            throw new IllegalArgumentException("Icon type, color, and size are required");
        }
        this.type = type;
        this.size = size;
        this.color = color;
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.translate(x, y);
            double scale = size / 24.0;
            g2.scale(scale, scale);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));
            draw(g2);
        } finally {
            g2.dispose();
        }
    }

    private void draw(Graphics2D g2) {
        switch (type) {
            case CHEF_HAT -> drawChefHat(g2);
            case PANTRY -> drawPantry(g2);
            case SEARCH -> drawSearch(g2);
            case SHOPPING_CART -> drawCart(g2);
            case CLOCK -> drawClock(g2);
            case REFRESH -> drawRefresh(g2);
            case EDIT -> drawEdit(g2);
            case DELETE -> drawDelete(g2);
            case APPLE -> drawApple(g2);
            case BANANA -> drawBanana(g2);
            case VEGETABLE -> drawVegetable(g2);
            case MEAT -> drawMeat(g2);
            case FISH -> drawFish(g2);
            case DAIRY -> drawDairy(g2);
            case EGG -> drawEgg(g2);
            case BREAD -> drawBread(g2);
            case GRAIN -> drawGrain(g2);
            case SEASONING -> drawSeasoning(g2);
            case DRINK -> drawDrink(g2);
            case PACKAGE -> drawPackage(g2);
            case REFRIGERATOR -> drawRefrigerator(g2);
            case SNOWFLAKE -> drawSnowflake(g2);
            default -> throw new IllegalStateException("Unknown icon type: " + type);
        }
    }

    private static void drawChefHat(Graphics2D g) {
        Path2D path = new Path2D.Double();
        path.moveTo(7, 15);
        path.lineTo(6, 10);
        path.curveTo(2, 10, 2, 4, 7, 4);
        path.curveTo(9, 1, 13, 1, 15, 4);
        path.curveTo(20, 3, 22, 9, 18, 11);
        path.lineTo(17, 15);
        g.draw(path);
        g.draw(new RoundRectangle2D.Double(7, 15, 10, 5, 1.5, 1.5));
    }

    private static void drawPantry(Graphics2D g) {
        g.draw(new RoundRectangle2D.Double(4, 3, 16, 18, 2, 2));
        g.draw(new Line2D.Double(4, 10, 20, 10));
        g.draw(new Line2D.Double(12, 10, 12, 21));
        g.draw(new Line2D.Double(9, 6, 15, 6));
        g.draw(new Line2D.Double(8.5, 14, 8.5, 17));
        g.draw(new Line2D.Double(15.5, 14, 15.5, 17));
    }

    private static void drawSearch(Graphics2D g) {
        g.draw(new Ellipse2D.Double(3, 3, 13, 13));
        g.draw(new Line2D.Double(14, 14, 21, 21));
    }

    private static void drawCart(Graphics2D g) {
        Path2D path = new Path2D.Double();
        path.moveTo(2, 4);
        path.lineTo(5, 4);
        path.lineTo(7.5, 15);
        path.lineTo(18, 15);
        path.lineTo(21, 7);
        path.lineTo(6, 7);
        g.draw(path);
        g.draw(new Ellipse2D.Double(7, 18, 2, 2));
        g.draw(new Ellipse2D.Double(17, 18, 2, 2));
    }

    private static void drawClock(Graphics2D g) {
        g.draw(new Ellipse2D.Double(3, 3, 18, 18));
        g.draw(new Line2D.Double(12, 7, 12, 12));
        g.draw(new Line2D.Double(12, 12, 16, 14));
    }

    private static void drawRefresh(Graphics2D g) {
        g.draw(new Arc2D.Double(4, 4, 16, 16, 35, 270, Arc2D.OPEN));
        Path2D arrow = new Path2D.Double();
        arrow.moveTo(17, 3);
        arrow.lineTo(21, 5);
        arrow.lineTo(18, 9);
        g.draw(arrow);
    }

    private static void drawEdit(Graphics2D g) {
        Path2D pencil = new Path2D.Double();
        pencil.moveTo(4, 20);
        pencil.lineTo(8, 19);
        pencil.lineTo(20, 7);
        pencil.lineTo(17, 4);
        pencil.lineTo(5, 16);
        pencil.closePath();
        g.draw(pencil);
        g.draw(new Line2D.Double(14.5, 6.5, 17.5, 9.5));
    }

    private static void drawDelete(Graphics2D g) {
        g.draw(new RoundRectangle2D.Double(6, 7, 12, 14, 2, 2));
        g.draw(new Line2D.Double(4, 7, 20, 7));
        g.draw(new Line2D.Double(9, 3, 15, 3));
        g.draw(new Line2D.Double(10, 11, 10, 17));
        g.draw(new Line2D.Double(14, 11, 14, 17));
    }

    private static void drawApple(Graphics2D g) {
        Path2D apple = new Path2D.Double();
        apple.moveTo(12, 8);
        apple.curveTo(6, 3, 3, 9, 5, 15);
        apple.curveTo(7, 22, 11, 20, 12, 18);
        apple.curveTo(14, 21, 18, 21, 20, 15);
        apple.curveTo(22, 9, 18, 4, 12, 8);
        g.draw(apple);
        g.draw(new Line2D.Double(12, 8, 13, 3));
        g.draw(new Arc2D.Double(13, 3, 6, 5, 180, -100, Arc2D.OPEN));
    }

    private static void drawBanana(Graphics2D g) {
        Path2D banana = new Path2D.Double();
        banana.moveTo(5, 5);
        banana.curveTo(8, 15, 15, 18, 21, 10);
        banana.curveTo(18, 22, 7, 22, 3, 9);
        banana.closePath();
        g.draw(banana);
    }

    private static void drawVegetable(Graphics2D g) {
        g.draw(new Ellipse2D.Double(5, 9, 14, 11));
        g.draw(new Arc2D.Double(3, 3, 9, 10, 270, 150, Arc2D.OPEN));
        g.draw(new Arc2D.Double(12, 3, 9, 10, 120, 150, Arc2D.OPEN));
        g.draw(new Line2D.Double(12, 4, 12, 11));
    }

    private static void drawMeat(Graphics2D g) {
        Path2D meat = new Path2D.Double();
        meat.moveTo(5, 7);
        meat.curveTo(11, 1, 21, 5, 20, 13);
        meat.curveTo(19, 20, 10, 22, 5, 17);
        meat.curveTo(2, 14, 2, 10, 5, 7);
        g.draw(meat);
        g.draw(new Ellipse2D.Double(8, 8, 6, 5));
    }

    private static void drawFish(Graphics2D g) {
        Path2D fish = new Path2D.Double();
        fish.moveTo(4, 12);
        fish.curveTo(8, 5, 16, 5, 20, 12);
        fish.curveTo(16, 19, 8, 19, 4, 12);
        fish.lineTo(1, 7);
        fish.lineTo(1, 17);
        fish.closePath();
        g.draw(fish);
        g.fill(new Ellipse2D.Double(15, 10, 1.5, 1.5));
    }

    private static void drawDairy(Graphics2D g) {
        Path2D carton = new Path2D.Double();
        carton.moveTo(7, 3);
        carton.lineTo(15, 3);
        carton.lineTo(19, 8);
        carton.lineTo(19, 21);
        carton.lineTo(5, 21);
        carton.lineTo(5, 8);
        carton.closePath();
        g.draw(carton);
        g.draw(new Line2D.Double(5, 8, 19, 8));
        g.draw(new Line2D.Double(15, 3, 12, 8));
    }

    private static void drawEgg(Graphics2D g) {
        Path2D egg = new Path2D.Double();
        egg.moveTo(12, 3);
        egg.curveTo(8, 3, 5, 11, 5, 15);
        egg.curveTo(5, 23, 19, 23, 19, 15);
        egg.curveTo(19, 11, 16, 3, 12, 3);
        g.draw(egg);
    }

    private static void drawBread(Graphics2D g) {
        Path2D bread = new Path2D.Double();
        bread.moveTo(6, 20);
        bread.lineTo(6, 10);
        bread.curveTo(1, 7, 4, 3, 9, 4);
        bread.curveTo(12, 1, 16, 3, 16, 5);
        bread.curveTo(22, 4, 23, 9, 18, 11);
        bread.lineTo(18, 20);
        bread.closePath();
        g.draw(bread);
    }

    private static void drawGrain(Graphics2D g) {
        g.draw(new Line2D.Double(12, 3, 12, 21));
        for (int y = 5; y <= 15; y += 4) {
            g.draw(new Arc2D.Double(5, y, 7, 5, 270, 110, Arc2D.OPEN));
            g.draw(new Arc2D.Double(12, y + 1, 7, 5, 160, 110, Arc2D.OPEN));
        }
    }

    private static void drawSeasoning(Graphics2D g) {
        g.draw(new RoundRectangle2D.Double(7, 8, 10, 13, 3, 3));
        g.draw(new RoundRectangle2D.Double(8, 3, 8, 5, 2, 2));
        g.fill(new Ellipse2D.Double(10, 5, 1, 1));
        g.fill(new Ellipse2D.Double(13, 5, 1, 1));
    }

    private static void drawDrink(Graphics2D g) {
        Path2D glass = new Path2D.Double();
        glass.moveTo(6, 4);
        glass.lineTo(8, 21);
        glass.lineTo(16, 21);
        glass.lineTo(18, 4);
        glass.closePath();
        g.draw(glass);
        g.draw(new Line2D.Double(8, 10, 17, 10));
        g.draw(new Line2D.Double(14, 3, 18, 8));
    }

    private static void drawPackage(Graphics2D g) {
        Path2D box = new Path2D.Double();
        box.moveTo(4, 7);
        box.lineTo(12, 3);
        box.lineTo(20, 7);
        box.lineTo(20, 17);
        box.lineTo(12, 21);
        box.lineTo(4, 17);
        box.closePath();
        g.draw(box);
        g.draw(new Line2D.Double(4, 7, 12, 11));
        g.draw(new Line2D.Double(20, 7, 12, 11));
        g.draw(new Line2D.Double(12, 11, 12, 21));
    }
    private static void drawRefrigerator(Graphics2D g) {
        g.draw(new RoundRectangle2D.Double(
                5, 2, 14, 20, 3, 3));

        g.draw(new Line2D.Double(5, 9, 19, 9));

        g.draw(new Line2D.Double(8, 5, 8, 7));
        g.draw(new Line2D.Double(8, 12, 8, 16));
    }

    private static void drawSnowflake(Graphics2D g) {
        for (int i = 0; i < 6; i++) {
            Graphics2D arm = (Graphics2D) g.create();

            arm.rotate(Math.toRadians(i * 60), 12, 12);

            arm.draw(new Line2D.Double(12, 12, 12, 2));
            arm.draw(new Line2D.Double(12, 7, 8, 3));
            arm.draw(new Line2D.Double(12, 7, 16, 3));

            arm.dispose();
        }
    }
}
