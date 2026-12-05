package cafe.drinks;

import java.util.Map;

public interface Drink {
    Temperature temperature();
    Map<String, Integer> ingredients();
    String name();
    int basePriceCents();
}