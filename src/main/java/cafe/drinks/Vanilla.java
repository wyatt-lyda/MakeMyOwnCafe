package cafe.drinks;

/** Adds one unit of vanilla to the wrapped drink. */
public final class Vanilla extends AddedIngredientDecorator {
    public Vanilla(Drink drink) {
        super(drink, "vanilla");
    }
}
