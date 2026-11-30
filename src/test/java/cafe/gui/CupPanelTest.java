package cafe.gui;

import cafe.drinks.Drink;
import cafe.drinks.Espresso;
import cafe.drinks.Latte;
import cafe.drinks.Milk;
import cafe.drinks.Temperature;
import cafe.factory.CustomerFactory;
import cafe.game.ServeResult;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CupPanelTest {
    private static final int WIDTH = 340;
    private static final int HEIGHT = 440;

    private Drink latte(Temperature temperature) {
        return new Latte(temperature, Map.of());
    }

    @Test
    void layersAreOrderedFromTheBottomOfTheCupToTheTop() {
        Map<String, Integer> ingredients = new LinkedHashMap<>();
        ingredients.put("foam", 1);
        ingredients.put("milk", 2);
        ingredients.put("espresso", 1);
        ingredients.put("caramel", 1);

        assertEquals(
                List.of("espresso", "caramel", "milk", "foam"),
                CupPanel.ingredientsInLayerOrder(ingredients)
        );
    }

    @Test
    void unknownIngredientsAreDrawnAtTheBottom() {
        Map<String, Integer> ingredients = new LinkedHashMap<>();
        ingredients.put("milk", 1);
        ingredients.put("sprinkles", 1);

        assertEquals(List.of("sprinkles", "milk"), CupPanel.ingredientsInLayerOrder(ingredients));
    }

    @Test
    void describesTheDrinkWithItsTemperatureAndName() {
        assertEquals("Hot Latte", CupPanel.describeDrink(latte(Temperature.HOT)));
        assertEquals("Iced Latte", CupPanel.describeDrink(latte(Temperature.ICED)));
    }

    @Test
    void describesAnEmptyCup() {
        assertEquals("empty cup", CupPanel.describeIngredients(latte(Temperature.HOT)));
    }

    @Test
    void describesIngredientsInLayerOrder() {
        Drink drink = new Milk(new Milk(new Espresso(latte(Temperature.HOT))));

        assertEquals("espresso x1, milk x2", CupPanel.describeIngredients(drink));
    }

    @Test
    void emptyPlaceholderIsDrawnWhenThereIsNoCup() {
        BufferedImage image = PaintTestSupport.paint(new CupPanel(), WIDTH, HEIGHT);

        assertTrue(PaintTestSupport.countPixelsDifferentFrom(image, Color.WHITE) > 0);
    }

    @Test
    void anEspressoLayerIsDrawnInsideTheCup() {
        CupPanel panel = new CupPanel();
        panel.drinkChanged(new Espresso(latte(Temperature.HOT)));

        BufferedImage image = PaintTestSupport.paint(panel, WIDTH, HEIGHT);

        // (170, 330) is just above the bottom of the 190-pixel-wide cup, well inside its walls.
        assertEquals(CafeTheme.colorOfIngredient("espresso").getRGB(), image.getRGB(170, 330));
    }

    @Test
    void hotAndIcedDrinksAreDrawnDifferently() {
        CupPanel hotPanel = new CupPanel();
        hotPanel.drinkChanged(new Espresso(latte(Temperature.HOT)));
        CupPanel icedPanel = new CupPanel();
        icedPanel.drinkChanged(new Espresso(latte(Temperature.ICED)));

        BufferedImage hotImage = PaintTestSupport.paint(hotPanel, WIDTH, HEIGHT);
        BufferedImage icedImage = PaintTestSupport.paint(icedPanel, WIDTH, HEIGHT);

        assertFalse(PaintTestSupport.sameImage(hotImage, icedImage));
    }

    @Test
    void servingTheDrinkClearsTheCup() {
        CupPanel panel = new CupPanel();
        BufferedImage emptyImage = PaintTestSupport.paint(panel, WIDTH, HEIGHT);
        panel.drinkChanged(new Espresso(latte(Temperature.HOT)));
        BufferedImage fullImage = PaintTestSupport.paint(panel, WIDTH, HEIGHT);
        assertFalse(PaintTestSupport.sameImage(emptyImage, fullImage));

        ServeResult result = new ServeResult(CustomerFactory.create("regular"), latte(Temperature.HOT), 100, 450);
        panel.drinkServed(result);

        assertTrue(PaintTestSupport.sameImage(emptyImage, PaintTestSupport.paint(panel, WIDTH, HEIGHT)));
    }

    @Test
    void aVeryFullCupIsStillDrawnWithoutErrors() {
        Drink drink = latte(Temperature.HOT);
        for (int shot = 0; shot < 20; shot++) {
            drink = new Espresso(drink);
        }
        CupPanel panel = new CupPanel();
        panel.drinkChanged(drink);

        assertDoesNotThrow(() -> PaintTestSupport.paint(panel, WIDTH, HEIGHT));
    }

    @Test
    void aTinyPanelIsDrawnWithoutErrors() {
        CupPanel panel = new CupPanel();
        panel.drinkChanged(new Espresso(latte(Temperature.ICED)));

        assertDoesNotThrow(() -> PaintTestSupport.paint(panel, 80, 80));
    }
}
