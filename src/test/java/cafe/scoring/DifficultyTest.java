package cafe.scoring;

import cafe.drinks.Drink;
import cafe.drinks.Espresso;
import cafe.drinks.Latte;
import cafe.drinks.Milk;
import cafe.drinks.Order;
import cafe.drinks.Temperature;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DifficultyTest {

    @Test
    void cozyUsesPartialCredit() {
        assertInstanceOf(PartialCreditScoringStrategy.class, Difficulty.COZY.createScoringStrategy());
    }

    @Test
    void baristaUsesExactRecipeScoring() {
        assertInstanceOf(RecipeScoringStrategy.class, Difficulty.BARISTA.createScoringStrategy());
    }

    @Test
    void everyDifficultyHasANameAndDescriptionForTheMenu() {
        for (Difficulty difficulty : Difficulty.values()) {
            assertFalse(difficulty.displayName().isBlank());
            assertFalse(difficulty.description().isBlank());
        }
    }

    @Test
    void cozyIsMoreForgivingThanBaristaForTheSameAlmostRightDrink() {
        Order order = new Order("Latte", Temperature.HOT, Map.of("espresso", 1, "milk", 2));
        Drink almostRight = new Milk(new Espresso(new Latte(Temperature.HOT, Map.of())));

        int cozyScore = Difficulty.COZY.createScoringStrategy().score(order, almostRight);
        int baristaScore = Difficulty.BARISTA.createScoringStrategy().score(order, almostRight);

        assertTrue(cozyScore > baristaScore);
    }
}
