package cafe.gui;

import cafe.customer.CustomerSource;
import cafe.factory.CustomerFactory;
import cafe.game.CafeGame;
import cafe.game.CafeShift;
import cafe.scoring.RecipeScoringStrategy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatusBarTest {
    private final CustomerSource regularCustomers = () -> CustomerFactory.create("regular");
    private final CafeShift shift = new CafeShift(new CafeGame(new RecipeScoringStrategy()), regularCustomers, 3);
    private final CafeController controller = new CafeController(shift);
    private final StatusBar statusBar = new StatusBar(shift);

    StatusBarTest() {
        shift.addListener(statusBar);
    }

    @Test
    void startsWithAWelcomeAndFullTotals() {
        assertEquals("Welcome!", statusBar.messageText());
        assertEquals("Customers left: 3", statusBar.customersLeftText());
        assertEquals("Earned: $0.00", statusBar.earnedText());
    }

    @Test
    void announcesTheArrivingCustomer() {
        controller.callNextCustomer();

        assertEquals("Make Alex's drink!", statusBar.messageText());
        assertEquals("Customers left: 3", statusBar.customersLeftText());
    }

    @Test
    void showsTheScoreMoneyAndRemainingCustomersAfterServing() {
        controller.callNextCustomer();
        controller.addIngredient("espresso");
        controller.addIngredient("milk");
        controller.addIngredient("milk");

        controller.serveDrink();

        assertEquals("Alex scored 100 / 100", statusBar.messageText());
        assertEquals("Customers left: 2", statusBar.customersLeftText());
        assertEquals("Earned: $4.50", statusBar.earnedText());
    }
}
