package cafe.gui;

import cafe.customer.Customer;
import cafe.drinks.Latte;
import cafe.drinks.Order;
import cafe.drinks.Temperature;
import cafe.factory.CustomerFactory;
import cafe.game.ServeResult;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CustomerPanelTest {
    private static final int WIDTH = 340;
    private static final int HEIGHT = 440;

    private ServeResult resultWithScore(Customer customer, int score) {
        return new ServeResult(customer, new Latte(Temperature.HOT, Map.of()), score, 100);
    }

    @Test
    void highScoresMakeTheCustomerHappy() {
        assertEquals(CustomerPanel.Reaction.HAPPY, CustomerPanel.reactionForScore(100));
        assertEquals(CustomerPanel.Reaction.HAPPY, CustomerPanel.reactionForScore(80));
    }

    @Test
    void middleScoresMakeTheCustomerOkay() {
        assertEquals(CustomerPanel.Reaction.OKAY, CustomerPanel.reactionForScore(79));
        assertEquals(CustomerPanel.Reaction.OKAY, CustomerPanel.reactionForScore(50));
    }

    @Test
    void lowScoresMakeTheCustomerUpset() {
        assertEquals(CustomerPanel.Reaction.UPSET, CustomerPanel.reactionForScore(49));
        assertEquals(CustomerPanel.Reaction.UPSET, CustomerPanel.reactionForScore(0));
    }

    @Test
    void everyFinishedReactionHasAHeadline() {
        assertFalse(CustomerPanel.headlineFor(CustomerPanel.Reaction.HAPPY).isBlank());
        assertFalse(CustomerPanel.headlineFor(CustomerPanel.Reaction.OKAY).isBlank());
        assertFalse(CustomerPanel.headlineFor(CustomerPanel.Reaction.UPSET).isBlank());
        assertTrue(CustomerPanel.headlineFor(CustomerPanel.Reaction.WAITING).isEmpty());
    }

    @Test
    void describesAnOrderWithIngredientsInAlphabeticalOrder() {
        Order order = new Order("Mocha", Temperature.ICED, Map.of("milk", 1, "espresso", 2, "chocolate", 1));

        assertEquals(
                List.of("One iced Mocha, please:", "  1 x chocolate", "  2 x espresso", "  1 x milk"),
                CustomerPanel.describeOrder(order)
        );
    }

    @Test
    void describesAnOrderWithNoIngredientsAsOneLine() {
        Order order = new Order("Latte", Temperature.HOT, Map.of());

        assertEquals(List.of("One hot Latte, please:"), CustomerPanel.describeOrder(order));
    }

    @Test
    void aWelcomeScreenIsDrawnBeforeAnyCustomerArrives() {
        BufferedImage image = PaintTestSupport.paint(new CustomerPanel(), WIDTH, HEIGHT);

        assertTrue(PaintTestSupport.countPixelsDifferentFrom(image, java.awt.Color.WHITE) > 0);
    }

    @Test
    void theArrivingCustomerChangesWhatIsDrawn() {
        CustomerPanel panel = new CustomerPanel();
        BufferedImage before = PaintTestSupport.paint(panel, WIDTH, HEIGHT);

        panel.customerArrived(CustomerFactory.create("regular"));

        assertFalse(PaintTestSupport.sameImage(before, PaintTestSupport.paint(panel, WIDTH, HEIGHT)));
    }

    @Test
    void differentReactionsAreDrawnDifferently() {
        Customer customer = CustomerFactory.create("regular");
        CustomerPanel happyPanel = new CustomerPanel();
        happyPanel.customerArrived(customer);
        happyPanel.drinkServed(resultWithScore(customer, 100));
        CustomerPanel okayPanel = new CustomerPanel();
        okayPanel.customerArrived(customer);
        okayPanel.drinkServed(resultWithScore(customer, 60));
        CustomerPanel upsetPanel = new CustomerPanel();
        upsetPanel.customerArrived(customer);
        upsetPanel.drinkServed(resultWithScore(customer, 10));

        BufferedImage happy = PaintTestSupport.paint(happyPanel, WIDTH, HEIGHT);
        BufferedImage okay = PaintTestSupport.paint(okayPanel, WIDTH, HEIGHT);
        BufferedImage upset = PaintTestSupport.paint(upsetPanel, WIDTH, HEIGHT);

        assertFalse(PaintTestSupport.sameImage(happy, okay));
        assertFalse(PaintTestSupport.sameImage(okay, upset));
        assertFalse(PaintTestSupport.sameImage(happy, upset));
    }

    @Test
    void severalCustomersInARowCycleThroughLooksWithoutErrors() {
        CustomerPanel panel = new CustomerPanel();

        for (int customerNumber = 0; customerNumber < 12; customerNumber++) {
            panel.customerArrived(CustomerFactory.create("regular"));
            assertDoesNotThrow(() -> PaintTestSupport.paint(panel, WIDTH, HEIGHT));
        }
    }
}
