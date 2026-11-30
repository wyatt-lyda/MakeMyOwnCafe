package cafe.drinks;

/** Adds one unit of milk to the wrapped drink. */
public final class Milk extends AddedIngredientDecorator {
    public Milk(Drink drink) {
        super(drink, "milk");
    }
}
