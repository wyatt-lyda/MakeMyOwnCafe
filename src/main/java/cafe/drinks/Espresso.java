package cafe.drinks;

/** Adds one unit of espresso to the wrapped drink. */
public final class Espresso extends AddedIngredientDecorator {
    public Espresso(Drink drink) {
        super(drink, "espresso");
    }
}
