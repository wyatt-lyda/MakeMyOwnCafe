package cafe.factory;

import cafe.drinks.Caramel;
import cafe.drinks.Chocolate;
import cafe.drinks.Drink;
import cafe.drinks.Espresso;
import cafe.drinks.Foam;
import cafe.drinks.Milk;
import cafe.drinks.Vanilla;

import java.util.List;

/**
 * Turns an ingredient NAME (what a button or a customer's order says) into the
 * matching decorator wrapped around a drink.
 */
public final class IngredientFactory {
    private static final List<String> AVAILABLE_INGREDIENTS =
            List.of("espresso", "milk", "vanilla", "chocolate", "caramel", "foam");

    private IngredientFactory() {
    }

    /** The ingredients the player can add, in the order the game screen shows them. */
    public static List<String> availableIngredients() {
        return AVAILABLE_INGREDIENTS;
    }

    /** Returns the drink wrapped with one more unit of the named ingredient. */
    public static Drink addIngredient(String ingredientName, Drink drink) {
        if (ingredientName == null) {
            throw new IllegalArgumentException("Ingredient name cannot be null");
        }

        return switch (ingredientName.toLowerCase()) {
            case "espresso" -> new Espresso(drink);
            case "milk" -> new Milk(drink);
            case "vanilla" -> new Vanilla(drink);
            case "chocolate" -> new Chocolate(drink);
            case "caramel" -> new Caramel(drink);
            case "foam" -> new Foam(drink);
            default -> throw new IllegalArgumentException(
                    "Unknown ingredient: " + ingredientName
            );
        };
    }
}
