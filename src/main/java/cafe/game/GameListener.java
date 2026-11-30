package cafe.game;

import cafe.customer.Customer;
import cafe.drinks.Drink;

/**
 * Observer interface: anything that wants to react to the shift (screen panels, a sound
 * player, a logger) implements this and registers with {@link CafeShift}.
 * Every method does nothing by default, so a listener only overrides the events it cares about.
 */
public interface GameListener {
    default void customerArrived(Customer customer) {
    }

    /** The cup being made was started or changed (new cup, or an ingredient was added). */
    default void drinkChanged(Drink drink) {
    }

    default void drinkServed(ServeResult result) {
    }

    default void shiftFinished(ShiftSummary summary) {
    }
}
