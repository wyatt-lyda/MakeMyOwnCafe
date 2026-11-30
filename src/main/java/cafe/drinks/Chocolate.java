package cafe.drinks;

/** Adds one unit of chocolate to the wrapped drink. */
public final class Chocolate extends AddedIngredientDecorator {
    public Chocolate(Drink drink) {
        super(drink, "chocolate");
    }
}
