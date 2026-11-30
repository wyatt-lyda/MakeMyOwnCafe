package cafe.drinks;

/** Adds one unit of caramel to the wrapped drink. */
public final class Caramel extends AddedIngredientDecorator {
    public Caramel(Drink drink) {
        super(drink, "caramel");
    }
}
