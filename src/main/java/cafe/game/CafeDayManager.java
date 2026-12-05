package cafe.game;

import cafe.factory.IngredientFactory;

import java.util.List;

public final class CafeDayManager {

    private int currentDay = 1;
    private static final int CUSTOMERS_ON_FIRST_DAY = 3;
    private static final int MAXIMUM_CUSTOMERS_PER_DAY = 7;
    private static final int INGREDIENTS_ON_FIRST_DAY = 2;
    private static final int FIRST_DAY_WITH_EVERY_INGREDIENT = 4;

    public int currentDay() {
        return currentDay;
    }

    public void nextDay() {
        currentDay++;
    }

    public int customersForDay() {
        return Math.min(CUSTOMERS_ON_FIRST_DAY + currentDay - 1, MAXIMUM_CUSTOMERS_PER_DAY);
    }

    public List<String> unlockedIngredients() {
        List<String> everyIngredient = IngredientFactory.availableIngredients();
        if (currentDay >= FIRST_DAY_WITH_EVERY_INGREDIENT) {
            return everyIngredient;
        }
        return everyIngredient.subList(0, INGREDIENTS_ON_FIRST_DAY + currentDay - 1);
    }

    public List<String> availableCustomerTypes() {
        return switch (currentDay) {
            case 1 -> List.of("regular");
            case 2 -> List.of("regular", "vanilla");
            case 3 -> List.of(
                    "regular", "vanilla", "mocha", "double"
            );
            default -> List.of(
                    "regular", "vanilla", "mocha",
                    "double", "caramel", "sweet"
            );
        };
    }
}