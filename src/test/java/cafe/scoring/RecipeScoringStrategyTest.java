package cafe.scoring;

import cafe.drinks.Cappuccino;
import cafe.drinks.Drink;
import cafe.drinks.Espresso;
import cafe.drinks.Latte;
import cafe.drinks.Milk;
import cafe.drinks.Order;
import cafe.drinks.Temperature;
import cafe.drinks.Vanilla;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RecipeScoringStrategyTest {
    private final ScoringStrategy strategy = new RecipeScoringStrategy();
    private final Order iceVanillaLatte =
            new Order("Latte", Temperature.ICED, Map.of("espresso", 1, "milk", 2, "vanilla", 1));

    private Drink latte(Temperature temperature, int espresso, int milk, int vanilla) {
        Drink drink = new Latte(temperature, Map.of());
        for (int unit = 0; unit < espresso; unit++) {
            drink = new Espresso(drink);
        }
        for (int unit = 0; unit < milk; unit++) {
            drink = new Milk(drink);
        }
        for (int unit = 0; unit < vanilla; unit++) {
            drink = new Vanilla(drink);
        }
        return drink;
    }

    @Test
    void aPerfectDrinkWithThreeIngredientsScoresOneHundred() {
        assertEquals(100, strategy.score(iceVanillaLatte, latte(Temperature.ICED, 1, 2, 1)));
    }

    @Test
    void oneWrongIngredientAmountOutOfThreeLosesAThirdOfTheIngredientPoints() {
        // 40 + 20 + (40 * 2 / 3 = 26)
        assertEquals(86, strategy.score(iceVanillaLatte, latte(Temperature.ICED, 1, 1, 1)));
    }

    @Test
    void allIngredientAmountsWrongKeepsTheTypeAndTemperaturePoints() {
        assertEquals(60, strategy.score(iceVanillaLatte, latte(Temperature.ICED, 3, 3, 3)));
    }

    @Test
    void wrongTemperatureLosesTwentyPoints() {
        assertEquals(80, strategy.score(iceVanillaLatte, latte(Temperature.HOT, 1, 2, 1)));
    }

    @Test
    void wrongDrinkTypeLosesFortyPoints() {
        Drink cappuccino = new Cappuccino(Temperature.ICED, Map.of());
        cappuccino = new Vanilla(new Milk(new Milk(new Espresso(cappuccino))));

        assertEquals(60, strategy.score(iceVanillaLatte, cappuccino));
    }

    @Test
    void fourIngredientsDivideTheIngredientPointsEvenly() {
        Order fourIngredients = new Order(
                "Latte", Temperature.HOT, Map.of("espresso", 1, "milk", 1, "vanilla", 1, "caramel", 1));
        Drink drink = new Vanilla(new Milk(new Espresso(new Latte(Temperature.HOT, Map.of()))));

        // three of four match: 40 + 20 + 40 * 3 / 4
        assertEquals(90, strategy.score(fourIngredients, drink));
    }

    @Test
    void anOrderWithNoIngredientsOnlyScoresTypeAndTemperature() {
        Order plainOrder = new Order("Latte", Temperature.HOT, Map.of());

        assertEquals(60, strategy.score(plainOrder, latte(Temperature.HOT, 0, 0, 0)));
    }
}
