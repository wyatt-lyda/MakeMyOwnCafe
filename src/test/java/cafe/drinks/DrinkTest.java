package cafe.drinks;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DrinkTest {

    @Test
    void eachDrinkHasItsNameAndPrice() {
        assertEquals("Latte", new Latte(Temperature.HOT, Map.of()).name());
        assertEquals(450, new Latte(Temperature.HOT, Map.of()).basePriceCents());
        assertEquals("Cappuccino", new Cappuccino(Temperature.HOT, Map.of()).name());
        assertEquals(400, new Cappuccino(Temperature.HOT, Map.of()).basePriceCents());
        assertEquals("Mocha", new Mocha(Temperature.ICED, Map.of()).name());
        assertEquals(500, new Mocha(Temperature.ICED, Map.of()).basePriceCents());
    }

    @Test
    void ingredientsAccumulateThroughDecorators() {
        Drink drink = new Latte(Temperature.HOT, Map.of());
        drink = new Espresso(drink);
        drink = new Milk(drink);
        drink = new Milk(drink);
        drink = new Vanilla(drink);

        assertEquals(Map.of("espresso", 1, "milk", 2, "vanilla", 1), drink.ingredients());
    }

    @Test
    void chocolateCaramelAndFoamEachAddOneUnit() {
        Drink drink = new Mocha(Temperature.HOT, Map.of());
        drink = new Foam(new Caramel(new Chocolate(drink)));

        assertEquals(Map.of("chocolate", 1, "caramel", 1, "foam", 1), drink.ingredients());
    }

    @Test
    void decoratorsKeepTheNameTemperatureAndPriceOfTheWrappedDrink() {
        Drink drink = new Chocolate(new Mocha(Temperature.ICED, Map.of()));

        assertEquals("Mocha", drink.name());
        assertEquals(Temperature.ICED, drink.temperature());
        assertEquals(500, drink.basePriceCents());
    }

    @Test
    void decoratorKeepsIngredientsAlreadyInTheBaseDrink() {
        Drink drink = new Espresso(new Latte(Temperature.HOT, Map.of("espresso", 1)));

        assertEquals(Map.of("espresso", 2), drink.ingredients());
    }
}