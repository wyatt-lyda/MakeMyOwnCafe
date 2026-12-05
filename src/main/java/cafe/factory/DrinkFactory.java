package cafe.factory;

import cafe.drinks.Cappuccino;
import cafe.drinks.Drink;
import cafe.drinks.Latte;
import cafe.drinks.Mocha;
import cafe.drinks.Temperature;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class DrinkFactory {
    private static final List<String> AVAILABLE_DRINK_TYPES =
            List.of("Latte", "Cappuccino", "Mocha");

    private DrinkFactory() {
    }

    /** The drinks on the menu, in the order the game screen shows them. */
    public static List<String> availableDrinkTypes() {
        return AVAILABLE_DRINK_TYPES;
    }

    /** A fresh cup of the given drink with nothing added yet. */
    public static Drink createEmptyDrink(String type, Temperature temperature) {
        if (type == null) {
            throw new IllegalArgumentException("Drink type cannot be null");
        }

        return switch (type.toLowerCase(Locale.ROOT)) {
            case "latte" -> new Latte(temperature, Map.of());
            case "cappuccino" -> new Cappuccino(temperature, Map.of());
            case "mocha" -> new Mocha(temperature, Map.of());
            default -> throw new IllegalArgumentException("Unknown drink type: " + type);
        };
    }

    public static Drink create(
            String type,
            Temperature temperature,
            Map<String, Integer> ingredients
    ) {
        if (type == null) {
            throw new IllegalArgumentException("Drink type cannot be null");
        }

        return switch (type.toLowerCase()) {
            case "latte" -> new Latte(temperature, ingredients);
            case "cappuccino" -> new Cappuccino(temperature, ingredients);
            case "mocha" -> new Mocha(temperature, ingredients);
            default -> throw new IllegalArgumentException(
                    "Unknown drink type: " + type
            );
        };
    }
}
