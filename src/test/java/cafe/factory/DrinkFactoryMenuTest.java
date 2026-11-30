package cafe.factory;

import cafe.drinks.Cappuccino;
import cafe.drinks.Drink;
import cafe.drinks.Latte;
import cafe.drinks.Mocha;
import cafe.drinks.Temperature;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DrinkFactoryMenuTest {

    @Test
    void menuListsAllDrinksInOrder() {
        assertEquals(
                List.of("Latte", "Cappuccino", "Mocha"),
                DrinkFactory.availableDrinkTypes()
        );
    }

    @Test
    void createsAnEmptyDrinkOfEveryMenuType() {
        assertInstanceOf(Latte.class, DrinkFactory.createEmptyDrink("Latte", Temperature.HOT));
        assertInstanceOf(Cappuccino.class, DrinkFactory.createEmptyDrink("Cappuccino", Temperature.ICED));
        assertInstanceOf(Mocha.class, DrinkFactory.createEmptyDrink("Mocha", Temperature.HOT));
    }

    @Test
    void emptyDrinkHasNoIngredients() {
        Drink drink = DrinkFactory.createEmptyDrink("Mocha", Temperature.ICED);

        assertTrue(drink.ingredients().isEmpty());
        assertEquals(Temperature.ICED, drink.temperature());
    }

    @Test
    void drinkNamesAreNotCaseSensitive() {
        assertInstanceOf(Mocha.class, DrinkFactory.createEmptyDrink("MOCHA", Temperature.HOT));
    }
}
