package cafe.scoring;

import cafe.drinks.Drink;
import cafe.drinks.Order;

import java.util.HashSet;
import java.util.Set;

import static cafe.scoring.ScoreWeights.*;

public final class RecipeScoringStrategy implements ScoringStrategy {
    @Override
    public int score(Order order, Drink drink) {
        int score = 0;

        if (order.drinkType().equalsIgnoreCase(drink.name())) score += DRINK_TYPE_POINTS;
        if (order.temperature() == drink.temperature()) score += TEMPERATURE_POINTS;

        // Everything that was ordered OR put in the cup counts, so adding something nobody asked for costs points.
        // Count the matches first and divide once at the end. (Dividing per ingredient loses points to rounding:
        // with 3 ingredients a perfect drink would score 39 instead of 40.)
        Set<String> ingredientNames = new HashSet<>(order.ingredients().keySet());
        ingredientNames.addAll(drink.ingredients().keySet());
        int matchingIngredients = 0;
        for (String ingredientName : ingredientNames) {
            int requested = order.ingredients().getOrDefault(ingredientName, 0);
            int made = drink.ingredients().getOrDefault(ingredientName, 0);
            if (requested == made) {
                matchingIngredients++;
            }
        }
        score += INGREDIENT_POINTS * matchingIngredients / Math.max(1, ingredientNames.size());

        return Math.min(score, PERFECT_SCORE);
    }
}