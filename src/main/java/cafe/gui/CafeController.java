package cafe.gui;

import cafe.drinks.Temperature;
import cafe.factory.DrinkFactory;
import cafe.game.CafeShift;

/**
 * CONTROLLER: turns button clicks into calls on the model ({@link CafeShift}). It never draws
 * anything; the views redraw themselves when the model notifies them.
 * It also remembers which cup type and temperature the player last picked, so a new customer
 * starts with the same cup ready.
 */
public final class CafeController {
    private final CafeShift shift;
    private String selectedDrinkType;
    private Temperature selectedTemperature = Temperature.HOT;

    public CafeController(CafeShift shift) {
        this.shift = shift;
        this.selectedDrinkType = DrinkFactory.availableDrinkTypes().get(0);
    }

    /** Calls the next customer and puts the currently selected cup on the counter. */
    public void callNextCustomer() {
        shift.startNextCustomer();
        shift.startDrink(selectedDrinkType, selectedTemperature);
    }

    public void chooseDrinkType(String drinkType) {
        selectedDrinkType = drinkType;
        shift.startDrink(selectedDrinkType, selectedTemperature);
    }

    public void chooseTemperature(Temperature temperature) {
        selectedTemperature = temperature;
        shift.startDrink(selectedDrinkType, selectedTemperature);
    }

    public void addIngredient(String ingredientName) {
        shift.addIngredient(ingredientName);
    }

    /** Throws the current cup away and starts an empty one of the selected type. */
    public void startCupOver() {
        shift.startDrink(selectedDrinkType, selectedTemperature);
    }

    public void serveDrink() {
        shift.serveDrink();
    }
}
