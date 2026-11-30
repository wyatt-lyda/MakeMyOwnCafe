package cafe.drinks;

/** Adds one unit of foam to the wrapped drink. */
public final class Foam extends AddedIngredientDecorator {
    public Foam(Drink drink) {
        super(drink, "foam");
    }
}
