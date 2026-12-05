package cafe.drinks;

import java.util.Map;

public final class Cappuccino extends BaseDrink {
    public Cappuccino(Temperature temperature, Map<String, Integer> ingredients) {
        super(temperature, ingredients);
    }

    @Override
    public String name() {
        return "Cappuccino";
    }

    @Override
    public int basePriceCents() {
        return 400;
    }
}
