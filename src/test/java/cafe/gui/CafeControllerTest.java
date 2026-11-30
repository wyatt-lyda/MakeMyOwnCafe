package cafe.gui;

import cafe.customer.CustomerSource;
import cafe.drinks.Temperature;
import cafe.factory.CustomerFactory;
import cafe.game.CafeGame;
import cafe.game.CafeShift;
import cafe.scoring.RecipeScoringStrategy;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CafeControllerTest {
    private final CustomerSource regularCustomers = () -> CustomerFactory.create("regular");
    private final CafeShift shift = new CafeShift(new CafeGame(new RecipeScoringStrategy()), regularCustomers, 2);
    private final CafeController controller = new CafeController(shift);

    @Test
    void callingTheNextCustomerAlsoPutsADefaultCupOnTheCounter() {
        controller.callNextCustomer();

        assertEquals("Alex", shift.currentCustomer().getName());
        assertEquals("Latte", shift.currentDrink().name());
        assertEquals(Temperature.HOT, shift.currentDrink().temperature());
    }

    @Test
    void choosingADrinkTypeStartsANewCupOfThatType() {
        controller.callNextCustomer();
        controller.addIngredient("milk");

        controller.chooseDrinkType("Mocha");

        assertEquals("Mocha", shift.currentDrink().name());
        assertTrue(shift.currentDrink().ingredients().isEmpty());
    }

    @Test
    void choosingATemperatureKeepsTheSelectedDrinkType() {
        controller.callNextCustomer();
        controller.chooseDrinkType("Cappuccino");

        controller.chooseTemperature(Temperature.ICED);

        assertEquals("Cappuccino", shift.currentDrink().name());
        assertEquals(Temperature.ICED, shift.currentDrink().temperature());
    }

    @Test
    void theNextCustomerStartsWithTheLastSelectedCup() {
        controller.callNextCustomer();
        controller.chooseDrinkType("Mocha");
        controller.chooseTemperature(Temperature.ICED);
        controller.serveDrink();

        controller.callNextCustomer();

        assertEquals("Mocha", shift.currentDrink().name());
        assertEquals(Temperature.ICED, shift.currentDrink().temperature());
    }

    @Test
    void addingIngredientsBuildsTheDrink() {
        controller.callNextCustomer();

        controller.addIngredient("espresso");
        controller.addIngredient("milk");
        controller.addIngredient("milk");

        assertEquals(Map.of("espresso", 1, "milk", 2), shift.currentDrink().ingredients());
    }

    @Test
    void startingTheCupOverEmptiesIt() {
        controller.callNextCustomer();
        controller.addIngredient("espresso");

        controller.startCupOver();

        assertTrue(shift.currentDrink().ingredients().isEmpty());
    }

    @Test
    void servingScoresTheDrinkAndFinishesTheCustomer() {
        controller.callNextCustomer();
        controller.addIngredient("espresso");
        controller.addIngredient("milk");
        controller.addIngredient("milk");

        controller.serveDrink();

        assertEquals(1, shift.customersServed());
        assertEquals(450, shift.totalEarnedCents());
        assertNull(shift.currentCustomer());
    }

    @Test
    void actionsBeforeACustomerArrivesAreRejectedByTheModel() {
        assertThrows(IllegalStateException.class, () -> controller.chooseDrinkType("Mocha"));
        assertThrows(IllegalStateException.class, controller::serveDrink);
    }
}
