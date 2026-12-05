package cafe.drinks;

import java.util.Map;

public final class Mocha extends BaseDrink {
    public Mocha(Temperature temperature, Map<String, Integer> ingredients) {
        super(temperature, ingredients);
    }

    @Override
    public String name() {
        return "Mocha";
    }

    @Override
    public int basePriceCents() {
        return 500;
    }
}
