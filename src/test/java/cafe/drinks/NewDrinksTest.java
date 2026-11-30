package cafe.drinks;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NewDrinksTest {

    @Test
    void cappuccinoHasItsNameAndPrice() {
        Drink cappuccino = new Cappuccino(Temperature.HOT, Map.of());

        assertEquals("Cappuccino", cappuccino.name());
        assertEquals(400, cappuccino.basePriceCents());
    }

    @Test
    void mochaHasItsNameAndPrice() {
        Drink mocha = new Mocha(Temperature.ICED, Map.of());

        assertEquals("Mocha", mocha.name());
        assertEquals(500, mocha.basePriceCents());
        assertEquals(Temperature.ICED, mocha.temperature());
    }

    @Test
    void chocolateCaramelAndFoamEachAddOneUnit() {
        Drink drink = new Mocha(Temperature.HOT, Map.of());
        drink = new Chocolate(drink);
        drink = new Caramel(drink);
        drink = new Foam(drink);

        assertEquals(
                Map.of("chocolate", 1, "caramel", 1, "foam", 1),
                drink.ingredients()
        );
    }

    @Test
    void addingTheSameIngredientTwiceAddsTwoUnits() {
        Drink drink = new Cappuccino(Temperature.HOT, Map.of());
        drink = new Foam(drink);
        drink = new Foam(drink);

        assertEquals(Map.of("foam", 2), drink.ingredients());
    }

    @Test
    void decoratorsKeepTheNameTemperatureAndPriceOfTheWrappedDrink() {
        Drink drink = new Mocha(Temperature.ICED, Map.of());
        drink = new Chocolate(drink);

        assertEquals("Mocha", drink.name());
        assertEquals(Temperature.ICED, drink.temperature());
        assertEquals(500, drink.basePriceCents());
    }

    @Test
    void decoratorKeepsIngredientsAlreadyInTheBaseDrink() {
        Drink drink = new Latte(Temperature.HOT, Map.of("espresso", 1));
        drink = new Espresso(drink);

        assertEquals(Map.of("espresso", 2), drink.ingredients());
    }
}
