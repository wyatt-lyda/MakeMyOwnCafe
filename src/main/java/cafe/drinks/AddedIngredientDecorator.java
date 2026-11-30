package cafe.drinks;

import java.util.HashMap;
import java.util.Map;

/**
 * A decorator that adds exactly one unit of one named ingredient to the drink it wraps.
 * Wrapping the same drink twice with the same decorator adds two units.
 *
 * Every ingredient decorator (Espresso, Milk, Vanilla, ...) only has to say WHICH
 * ingredient it adds, so the "copy the map and add one" logic lives here once.
 */
public abstract class AddedIngredientDecorator extends DrinkDecorator {
    private final String ingredientName;

    protected AddedIngredientDecorator(Drink drink, String ingredientName) {
        super(drink);
        this.ingredientName = ingredientName;
    }

    @Override
    public Map<String, Integer> ingredients() {
        Map<String, Integer> combinedIngredients = new HashMap<>(super.ingredients());

        combinedIngredients.merge(ingredientName, 1, Integer::sum);

        return Map.copyOf(combinedIngredients);
    }
}
