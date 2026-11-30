package cafe.gui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/** Helpers that let tests "see" what a component draws, without opening a window. */
final class PaintTestSupport {
    private PaintTestSupport() {
    }

    /** Lays the component out at the given size and paints it onto a white image. */
    static BufferedImage paint(JComponent component, int width, int height) {
        component.setSize(width, height);
        component.addNotify();
        layOutTree(component);

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, width, height);
        component.printAll(graphics);
        graphics.dispose();
        return image;
    }

    private static void layOutTree(Container container) {
        container.doLayout();
        for (Component child : container.getComponents()) {
            if (child instanceof Container childContainer) {
                layOutTree(childContainer);
            }
        }
    }

    static int countPixelsDifferentFrom(BufferedImage image, Color color) {
        int count = 0;
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                if (image.getRGB(x, y) != color.getRGB()) {
                    count++;
                }
            }
        }
        return count;
    }

    static boolean sameImage(BufferedImage first, BufferedImage second) {
        for (int x = 0; x < first.getWidth(); x++) {
            for (int y = 0; y < first.getHeight(); y++) {
                if (first.getRGB(x, y) != second.getRGB(x, y)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Finds the first component of the given type anywhere inside a container. */
    static <T extends Component> T findFirst(Container container, Class<T> type) {
        for (Component child : container.getComponents()) {
            if (type.isInstance(child)) {
                return type.cast(child);
            }
            if (child instanceof Container childContainer) {
                T found = findFirst(childContainer, type);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
