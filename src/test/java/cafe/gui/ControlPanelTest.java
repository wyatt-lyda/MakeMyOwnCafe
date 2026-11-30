package cafe.gui;

import cafe.customer.CustomerSource;
import cafe.drinks.Temperature;
import cafe.factory.CustomerFactory;
import cafe.game.CafeGame;
import cafe.game.CafeShift;
import cafe.scoring.RecipeScoringStrategy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ControlPanelTest {
    private final CustomerSource regularCustomers = () -> CustomerFactory.create("regular");
    private final CafeShift shift = new CafeShift(new CafeGame(new RecipeScoringStrategy()), regularCustomers, 2);
    private final CafeController controller = new CafeController(shift);
    private final ControlPanel panel = new ControlPanel(controller);

    ControlPanelTest() {
        shift.addListener(panel);
    }

    @Test
    void everythingIsDisabledBeforeTheFirstCustomer() {
        assertFalse(panel.isServeEnabled());
        assertFalse(panel.isNextCustomerEnabled());
        assertFalse(panel.isIngredientEnabled("milk"));
    }

    @Test
    void makingControlsTurnOnWhenACustomerAndCupAreReady() {
        controller.callNextCustomer();

        assertTrue(panel.isServeEnabled());
        assertTrue(panel.isIngredientEnabled("milk"));
        assertFalse(panel.isNextCustomerEnabled());
    }

    @Test
    void theSelectedCupAndTemperatureAreHighlighted() {
        controller.callNextCustomer();
        controller.chooseDrinkType("Mocha");
        controller.chooseTemperature(Temperature.ICED);

        assertTrue(panel.isDrinkTypeHighlighted("Mocha"));
        assertFalse(panel.isDrinkTypeHighlighted("Latte"));
        assertTrue(panel.isTemperatureHighlighted(Temperature.ICED));
        assertFalse(panel.isTemperatureHighlighted(Temperature.HOT));
    }

    @Test
    void clickingAnIngredientButtonAddsItToTheCup() {
        controller.callNextCustomer();

        panel.ingredientButton("caramel").doClick();

        assertEquals(1, shift.currentDrink().ingredients().get("caramel"));
    }

    @Test
    void clickingServeServesTheDrinkAndEnablesTheNextCustomerButton() {
        controller.callNextCustomer();

        panel.serveButton().doClick();

        assertEquals(1, shift.customersServed());
        assertFalse(panel.isServeEnabled());
        assertFalse(panel.isIngredientEnabled("milk"));
        assertTrue(panel.isNextCustomerEnabled());
    }

    @Test
    void clickingNextCustomerBringsInTheNextCustomer() {
        controller.callNextCustomer();
        panel.serveButton().doClick();

        panel.nextCustomerButton().doClick();

        assertNotNull(shift.currentCustomer());
        assertTrue(panel.isServeEnabled());
        assertFalse(panel.isNextCustomerEnabled());
    }

    @Test
    void everythingIsDisabledWhenTheShiftIsOver() {
        controller.callNextCustomer();
        panel.serveButton().doClick();
        panel.nextCustomerButton().doClick();
        panel.serveButton().doClick();

        assertTrue(shift.isShiftOver());
        assertFalse(panel.isServeEnabled());
        assertFalse(panel.isNextCustomerEnabled());
    }
}
