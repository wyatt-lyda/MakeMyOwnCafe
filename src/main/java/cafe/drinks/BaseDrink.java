package cafe.drinks;

import java.util.Map;

/** A real cup of a drink (as opposed to a decorator around one): it holds its own temperature and ingredients. */
public abstract class BaseDrink implements Drink {
    private final Temperature temperature;
    private final Map<String, Integer> ingredients;

    protected BaseDrink(Temperature temperature, Map<String, Integer> ingredients) {
        this.temperature = temperature;
        this.ingredients = Map.copyOf(ingredients);
    }

    @Override
    public Temperature temperature() {
        return temperature;
    }

    @Override
    public Map<String, Integer> ingredients() {
        return ingredients;
    }
}