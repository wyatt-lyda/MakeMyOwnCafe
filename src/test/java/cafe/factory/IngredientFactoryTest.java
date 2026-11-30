package cafe.factory;

import cafe.drinks.Drink;
import cafe.drinks.Latte;
import cafe.drinks.Temperature;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class IngredientFactoryTest {

    private Drink emptyLatte() {
        return new Latte(Temperature.HOT, Map.of());
    }

    @Test
    void everyAvailableIngredientCanBeAdded() {
        for (String ingredientName : IngredientFactory.availableIngredients()) {
            Drink drink = IngredientFactory.addIngredient(ingredientName, emptyLatte());

            assertEquals(Map.of(ingredientName, 1), drink.ingredients());
        }
    }

    @Test
    void ingredientNamesAreNotCaseSensitive() {
        Drink drink = IngredientFactory.addIngredient("CARAMEL", emptyLatte());

        assertEquals(Map.of("caramel", 1), drink.ingredients());
    }

    @Test
    void addingIngredientsOneAfterAnotherAccumulates() {
        Drink drink = emptyLatte();
        drink = IngredientFactory.addIngredient("espresso", drink);
        drink = IngredientFactory.addIngredient("milk", drink);
        drink = IngredientFactory.addIngredient("milk", drink);

        assertEquals(Map.of("espresso", 1, "milk", 2), drink.ingredients());
    }

    @Test
    void rejectsUnknownIngredient() {
        assertThrows(IllegalArgumentException.class, () ->
                IngredientFactory.addIngredient("pickles", emptyLatte())
        );
    }

    @Test
    void rejectsNullIngredient() {
        assertThrows(IllegalArgumentException.class, () ->
                IngredientFactory.addIngredient(null, emptyLatte())
        );
    }
}
