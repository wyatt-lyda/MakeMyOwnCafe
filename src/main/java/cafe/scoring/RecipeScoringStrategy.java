package cafe.scoring;

import cafe.drinks.Drink;
import cafe.drinks.Order;

public final class RecipeScoringStrategy implements ScoringStrategy {
    @Override
    public int score(Order order, Drink drink) {
        int score = 0;

        if (order.drinkType().equalsIgnoreCase(drink.name())) score += 40;
        if (order.temperature() == drink.temperature()) score += 20;

        // Count the matching ingredients first and divide once at the end.
        // (Dividing 40 by the ingredient count for each ingredient loses points to rounding:
        // with 3 ingredients a perfect drink would score 39 instead of 40.)
        int matchingIngredients = 0;
        for (var ingredient : order.ingredients().entrySet()) {
            int requested = ingredient.getValue();
            int made = drink.ingredients().getOrDefault(ingredient.getKey(), 0);

            if (requested == made) {
                matchingIngredients++;
            }
        }
        score += 40 * matchingIngredients / Math.max(1, order.ingredients().size());

        return Math.min(score, 100);
    }
}
