package cafe.game;

import cafe.customer.Customer;
import cafe.drinks.Drink;

/** What happened when the player handed a drink to a customer. */
public record ServeResult(Customer customer, Drink servedDrink, int score, int earnedCents) {
}
