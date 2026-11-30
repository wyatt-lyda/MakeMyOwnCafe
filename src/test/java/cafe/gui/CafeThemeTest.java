package cafe.gui;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

class CafeThemeTest {

    @Test
    void everyIngredientThePlayerCanAddHasItsOwnColor() {
        Color unknownColor = CafeTheme.colorOfIngredient("not-an-ingredient");

        for (String ingredientName : cafe.factory.IngredientFactory.availableIngredients()) {
            assertNotEquals(unknownColor, CafeTheme.colorOfIngredient(ingredientName), ingredientName);
        }
    }

    @Test
    void ingredientColorsAreAllDifferentSoLayersCanBeTold() {
        long distinctColors = cafe.factory.IngredientFactory.availableIngredients().stream()
                .map(CafeTheme::colorOfIngredient)
                .distinct()
                .count();

        assertEquals(cafe.factory.IngredientFactory.availableIngredients().size(), distinctColors);
    }

    @Test
    void fontsHaveTheRequestedStyleAndSize() {
        Font font = CafeTheme.font(Font.BOLD, 22f);

        assertEquals(22, font.getSize());
        assertTrue(font.isBold());
    }

    @Test
    void cardShapeLeavesAMarginAroundThePanel() {
        assertEquals(4.0, CafeTheme.cardShape(100, 80).getBounds2D().getX());
        assertEquals(92.0, CafeTheme.cardShape(100, 80).getBounds2D().getWidth());
    }

    @Test
    void paintCardDrawsABorderInsideTheGivenArea() {
        javax.swing.JPanel panel = new CardPanel(new java.awt.FlowLayout());

        BufferedImage image = PaintTestSupport.paint(panel, 120, 90);

        assertTrue(PaintTestSupport.countPixelsDifferentFrom(image, Color.WHITE) > 0);
    }
}
