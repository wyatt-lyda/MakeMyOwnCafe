package cafe.scoring;

import cafe.drinks.Drink;
import cafe.drinks.Order;
import static cafe.scoring.ScoreWeights.*;

import java.util.HashSet;
import java.util.Set;

/**
 * The forgiving ("Cozy") scorer: close ingredient amounts earn partial credit instead of
 * all-or-nothing. 40 points for the drink type, 20 for the temperature, and 40 shared
 * across the requested ingredients.
 */
public final class PartialCreditScoringStrategy implements ScoringStrategy {
    private static final int DRINK_TYPE_POINTS = 40;
    private static final int TEMPERATURE_POINTS = 20;
    private static final int INGREDIENT_POINTS = 40;

    @Override
    public int score(Order order, Drink drink) {
        double score = 0;

        if (order.drinkType().equalsIgnoreCase(drink.name())) {
            score += DRINK_TYPE_POINTS;
        }
        if (order.temperature() == drink.temperature()) {
            score += TEMPERATURE_POINTS;
        }
        score += ingredientPoints(order, drink);

        return (int) Math.min(score, PERFECT_SCORE);
    }

    private double ingredientPoints(Order order, Drink drink) {
        Set<String> ingredientNames = new HashSet<>(order.ingredients().keySet());
        ingredientNames.addAll(drink.ingredients().keySet());
        if (ingredientNames.isEmpty()) {
            return INGREDIENT_POINTS;
        }

        double totalCloseness = 0;
        for (String ingredientName : ingredientNames) {
            int requestedAmount = order.ingredients().getOrDefault(ingredientName, 0);
            int madeAmount = drink.ingredients().getOrDefault(ingredientName, 0);
            totalCloseness += closeness(requestedAmount, madeAmount);
        }
        return INGREDIENT_POINTS * totalCloseness / ingredientNames.size();
    }

    /** 1.0 when the amounts match, 0.5 when one is half the other, 0.0 when one is missing. */
    private double closeness(int requestedAmount, int madeAmount) {
        int largerAmount = Math.max(requestedAmount, madeAmount);
        if (largerAmount == 0) {
            return 1.0;
        }

        int difference = Math.abs(requestedAmount - madeAmount);
        return 1.0 - (double) difference / largerAmount;
    }
}
