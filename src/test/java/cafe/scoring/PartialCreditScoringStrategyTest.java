package cafe.scoring;

import cafe.drinks.Cappuccino;
import cafe.drinks.Drink;
import cafe.drinks.Espresso;
import cafe.drinks.Latte;
import cafe.drinks.Milk;
import cafe.drinks.Order;
import cafe.drinks.Temperature;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PartialCreditScoringStrategyTest {
    private final ScoringStrategy strategy = new PartialCreditScoringStrategy();
    private final Order hotLatteOrder = new Order("Latte", Temperature.HOT, Map.of("espresso", 1, "milk", 2));

    private Drink latte(Temperature temperature, int espressoShots, int milkSplashes) {
        Drink drink = new Latte(temperature, Map.of());
        for (int shot = 0; shot < espressoShots; shot++) {
            drink = new Espresso(drink);
        }
        for (int splash = 0; splash < milkSplashes; splash++) {
            drink = new Milk(drink);
        }
        return drink;
    }

    @Test
    void perfectDrinkScoresOneHundred() {
        assertEquals(100, strategy.score(hotLatteOrder, latte(Temperature.HOT, 1, 2)));
    }

    @Test
    void oneMilkMissingEarnsHalfCreditForThatIngredient() {
        // espresso 1.0 + milk 0.5 -> 40 * 1.5 / 2 = 30 ingredient points, plus 60
        assertEquals(90, strategy.score(hotLatteOrder, latte(Temperature.HOT, 1, 1)));
    }

    @Test
    void aCompletelyMissingIngredientEarnsNoCreditForIt() {
        // espresso 1.0 + milk 0.0 -> 20 ingredient points, plus 60
        assertEquals(80, strategy.score(hotLatteOrder, latte(Temperature.HOT, 1, 0)));
    }

    @Test
    void tooMuchOfAnIngredientAlsoLosesPartialCredit() {
        // milk 2 vs 4 -> 0.5, espresso 1.0 -> 30 points, plus 60
        assertEquals(90, strategy.score(hotLatteOrder, latte(Temperature.HOT, 1, 4)));
    }

    @Test
    void wrongTemperatureLosesTwentyPoints() {
        assertEquals(80, strategy.score(hotLatteOrder, latte(Temperature.ICED, 1, 2)));
    }

    @Test
    void wrongDrinkTypeLosesFortyPoints() {
        Drink cappuccino = new Cappuccino(Temperature.HOT, Map.of());
        cappuccino = new Espresso(cappuccino);
        cappuccino = new Milk(cappuccino);
        cappuccino = new Milk(cappuccino);

        assertEquals(60, strategy.score(hotLatteOrder, cappuccino));
    }

    @Test
    void emptyCupOfTheRightDrinkAndTemperatureEarnsOnlyThoseSixtyPoints() {
        assertEquals(60, strategy.score(hotLatteOrder, latte(Temperature.HOT, 0, 0)));
    }

    @Test
    void anOrderWithNoIngredientsGivesFullIngredientPoints() {
        Order plainOrder = new Order("Latte", Temperature.HOT, Map.of());

        assertEquals(100, strategy.score(plainOrder, latte(Temperature.HOT, 0, 0)));
    }

    @Test
    void drinkTypeComparisonIgnoresCase() {
        Order lowercaseOrder = new Order("latte", Temperature.HOT, Map.of("espresso", 1, "milk", 2));

        assertEquals(100, strategy.score(lowercaseOrder, latte(Temperature.HOT, 1, 2)));
    }

    @Test
    void zeroRequestedAndMadeIngredientEarnsFullCredit() {
        Order zeroIngredientOrder = new Order(
                "Latte", Temperature.HOT, Map.of("milk", 0));

        assertEquals(100, strategy.score(
                zeroIngredientOrder, latte(Temperature.HOT, 0, 0)));
    }
}
