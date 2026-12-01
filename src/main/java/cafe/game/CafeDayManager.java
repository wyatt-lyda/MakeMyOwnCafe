package cafe.game;

import java.util.List;

public final class CafeDayManager {

    private int currentDay = 1;

    public int currentDay() {
        return currentDay;
    }

    public void nextDay() {
        currentDay++;
    }

    public int customersForDay() {
        return Math.min(currentDay + 2, 7);
    }

    public List<String> unlockedIngredients() {
        return switch (currentDay) {
            case 1 -> List.of(
                    "espresso", "milk"
            );
            case 2 -> List.of(
                    "espresso", "milk", "vanilla"
            );
            case 3 -> List.of(
                    "espresso", "milk", "vanilla",
                    "chocolate"
            );
            default -> List.of(
                    "espresso", "milk", "vanilla",
                    "chocolate", "foam", "caramel"
            );
        };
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