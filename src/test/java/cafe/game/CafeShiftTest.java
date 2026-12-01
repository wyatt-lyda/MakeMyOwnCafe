package cafe.game;

import cafe.customer.Customer;
import cafe.customer.CustomerSource;
import cafe.drinks.Drink;
import cafe.drinks.Order;
import cafe.drinks.Temperature;
import cafe.factory.CustomerFactory;
import cafe.scoring.RecipeScoringStrategy;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CafeShiftTest {

    /** Hands out the same customer type every time, so tests know the order in advance. */
    private static CustomerSource alwaysCustomerType(String customerType) {
        return () -> CustomerFactory.create(customerType);
    }

    /** Remembers every event it hears, in order. */
    private static final class RecordingListener implements GameListener {
        final List<String> events = new ArrayList<>();
        ServeResult lastResult;
        ShiftSummary lastSummary;

        @Override
        public void customerArrived(Customer customer) {
            events.add("arrived:" + customer.getName());
        }

        @Override
        public void drinkChanged(Drink drink) {
            events.add("changed:" + drink.name());
        }

        @Override
        public void drinkServed(ServeResult result) {
            events.add("served");
            lastResult = result;
        }

        @Override
        public void shiftFinished(ShiftSummary summary) {
            events.add("finished");
            lastSummary = summary;
        }
    }

    private CafeShift shiftWith(String customerType, int customersInShift) {
        return new CafeShift(
                new CafeGame(new RecipeScoringStrategy()),
                alwaysCustomerType(customerType),
                customersInShift
        );
    }

    /** Makes the regular customer's order exactly: hot latte, 1 espresso, 2 milk. */
    private void makePerfectRegularLatte(CafeShift shift) {
        shift.startDrink("Latte", Temperature.HOT);
        shift.addIngredient("espresso");
        shift.addIngredient("milk");
        shift.addIngredient("milk");
    }

    @Test
    void startingACustomerNotifiesListenersAndSetsTheCurrentCustomer() {
        CafeShift shift = shiftWith("regular", 2);
        RecordingListener listener = new RecordingListener();
        shift.addListener(listener);

        shift.startNextCustomer();

        assertEquals(List.of("arrived:Alex"), listener.events);
        assertEquals("Alex", shift.currentCustomer().getName());
        assertNull(shift.currentDrink());
    }

    @Test
    void startingAndChangingADrinkNotifiesListeners() {
        CafeShift shift = shiftWith("regular", 2);
        RecordingListener listener = new RecordingListener();
        shift.addListener(listener);
        shift.startNextCustomer();

        shift.startDrink("Latte", Temperature.HOT);
        shift.addIngredient("espresso");

        assertEquals(List.of("arrived:Alex", "changed:Latte", "changed:Latte"), listener.events);
        assertEquals(1, shift.currentDrink().ingredients().get("espresso"));
    }

    @Test
    void startingADrinkAgainThrowsTheCupAwayAndStartsOver() {
        CafeShift shift = shiftWith("regular", 2);
        shift.startNextCustomer();
        shift.startDrink("Latte", Temperature.HOT);
        shift.addIngredient("milk");

        shift.startDrink("Mocha", Temperature.ICED);

        assertTrue(shift.currentDrink().ingredients().isEmpty());
        assertEquals("Mocha", shift.currentDrink().name());
        assertEquals(Temperature.ICED, shift.currentDrink().temperature());
    }

    @Test
    void servingAPerfectDrinkScoresOneHundredAndPaysTheMenuPrice() {
        CafeShift shift = shiftWith("regular", 2);
        shift.startNextCustomer();
        makePerfectRegularLatte(shift);

        ServeResult result = shift.serveDrink();

        assertEquals(100, result.score());
        assertEquals(450, result.earnedCents());
        assertEquals(450, shift.totalEarnedCents());
        assertEquals("Alex", result.customer().getName());
    }

    @Test
    void paymentIsScaledByTheScore() {
        CafeShift shift = shiftWith("regular", 2);
        shift.startNextCustomer();
        shift.startDrink("Latte", Temperature.ICED);   // wrong temperature: 80 points (strict scoring)
        shift.addIngredient("espresso");
        shift.addIngredient("milk");
        shift.addIngredient("milk");

        ServeResult result = shift.serveDrink();

        assertEquals(80, result.score());
        assertEquals(360, result.earnedCents());       // 450 * 80 / 100
    }

    @Test
    void servingClearsTheCustomerAndTheCupAndCountsTheCustomer() {
        CafeShift shift = shiftWith("regular", 3);
        shift.startNextCustomer();
        makePerfectRegularLatte(shift);

        shift.serveDrink();

        assertNull(shift.currentCustomer());
        assertNull(shift.currentDrink());
        assertEquals(1, shift.customersServed());
        assertEquals(2, shift.customersRemaining());
        assertFalse(shift.isShiftOver());
    }

    @Test
    void theShiftEndsAfterTheLastCustomerAndListenersGetASummary() {
        CafeShift shift = shiftWith("regular", 2);
        RecordingListener listener = new RecordingListener();
        shift.addListener(listener);

        for (int customerNumber = 0; customerNumber < 2; customerNumber++) {
            shift.startNextCustomer();
            makePerfectRegularLatte(shift);
            shift.serveDrink();
        }

        assertTrue(shift.isShiftOver());
        assertEquals("finished", listener.events.get(listener.events.size() - 1));
        assertEquals(2, listener.lastSummary.customersServed());
        assertEquals(100, listener.lastSummary.averageScore());
        assertEquals(900, listener.lastSummary.totalEarnedCents());
    }

    @Test
    void shiftFinishedIsOnlySentOnce() {
        CafeShift shift = shiftWith("regular", 1);
        RecordingListener listener = new RecordingListener();
        shift.addListener(listener);

        shift.startNextCustomer();
        makePerfectRegularLatte(shift);
        shift.serveDrink();

        assertEquals(1, listener.events.stream().filter("finished"::equals).count());
    }

    @Test
    void aRemovedListenerHearsNothingMore() {
        CafeShift shift = shiftWith("regular", 2);
        RecordingListener listener = new RecordingListener();
        shift.addListener(listener);
        shift.removeListener(listener);

        shift.startNextCustomer();

        assertTrue(listener.events.isEmpty());
    }

    @Test
    void everyRegisteredListenerIsNotified() {
        CafeShift shift = shiftWith("regular", 2);
        RecordingListener first = new RecordingListener();
        RecordingListener second = new RecordingListener();
        shift.addListener(first);
        shift.addListener(second);

        shift.startNextCustomer();

        assertEquals(first.events, second.events);
        assertFalse(first.events.isEmpty());
    }

    @Test
    void aListenerMayRemoveItselfWhileBeingNotified() {
        CafeShift shift = shiftWith("regular", 2);
        shift.addListener(new GameListener() {
            @Override
            public void customerArrived(Customer customer) {
                shift.removeListener(this);
            }
        });

        assertDoesNotThrow(shift::startNextCustomer);
    }

    @Test
    void cannotStartTheNextCustomerWhileOneIsStillWaiting() {
        CafeShift shift = shiftWith("regular", 2);
        shift.startNextCustomer();

        assertThrows(IllegalStateException.class, shift::startNextCustomer);
    }

    @Test
    void cannotStartACustomerAfterTheShiftIsOver() {
        CafeShift shift = shiftWith("regular", 1);
        shift.startNextCustomer();
        makePerfectRegularLatte(shift);
        shift.serveDrink();

        assertThrows(IllegalStateException.class, shift::startNextCustomer);
    }

    @Test
    void cannotMakeOrServeADrinkWithoutACustomer() {
        CafeShift shift = shiftWith("regular", 2);

        assertThrows(IllegalStateException.class, () -> shift.startDrink("Latte", Temperature.HOT));
        assertThrows(IllegalStateException.class, () -> shift.addIngredient("milk"));
        assertThrows(IllegalStateException.class, shift::serveDrink);
    }

    @Test
    void cannotAddIngredientsOrServeBeforeStartingADrink() {
        CafeShift shift = shiftWith("regular", 2);
        shift.startNextCustomer();

        assertThrows(IllegalStateException.class, () -> shift.addIngredient("milk"));
        assertThrows(IllegalStateException.class, shift::serveDrink);
    }

    @Test
    void aShiftNeedsAtLeastOneCustomer() {
        assertThrows(IllegalArgumentException.class, () -> shiftWith("regular", 0));
    }

    @Test
    void summaryTracksTotalsAcrossCustomers() {
        CafeShift shift = shiftWith("regular", 3);
        shift.startNextCustomer();
        makePerfectRegularLatte(shift);
        shift.serveDrink();

        ShiftSummary summary = shift.summary();

        assertEquals(1, summary.customersServed());
        assertEquals(100, summary.totalScore());
        assertEquals(450, summary.totalEarnedCents());
    }

    @Test
    void everyCustomerTypeCanBeServedPerfectlyByFollowingTheirOrder() {
        for (String customerType : CustomerFactory.availableCustomerTypes()) {
            CafeShift shift = shiftWith(customerType, 1);
            shift.startNextCustomer();
            Order order = shift.currentCustomer().getOrder();

            shift.startDrink(order.drinkType(), order.temperature());
            for (Map.Entry<String, Integer> ingredient : order.ingredients().entrySet()) {
                for (int unit = 0; unit < ingredient.getValue(); unit++) {
                    shift.addIngredient(ingredient.getKey());
                }
            }

            assertEquals(100, shift.serveDrink().score(), customerType);
        }
    }

    @Test
    void defaultListenerHandlesAllEvents() {
        CafeShift shift = shiftWith("regular", 1);
        GameListener listener = new GameListener() {};

        shift.addListener(listener);

        assertDoesNotThrow(() -> {
            shift.startNextCustomer();
            makePerfectRegularLatte(shift);
            shift.serveDrink();
        });
    }

    @Test
    void emptyShiftHasZeroAverageScore() {
        CafeShift shift = shiftWith("regular", 2);

        ShiftSummary summary = shift.summary();

        assertEquals(0, summary.customersServed());
        assertEquals(0, summary.totalScore());
        assertEquals(0, summary.totalEarnedCents());
        assertEquals(0, summary.averageScore());
    }

    @Test
    void defaultShiftUnlocksAllIngredients() {
        CafeShift shift = shiftWith("regular", 3);

        assertEquals(
                List.of("espresso", "milk", "vanilla",
                        "chocolate", "caramel", "foam"),
                shift.unlockedIngredients()
        );
    }

    @Test
    void shiftOnlyAllowsUnlockedIngredients() {
        CafeShift shift = new CafeShift(
                new CafeGame(new RecipeScoringStrategy()),
                alwaysCustomerType("regular"),
                3,
                List.of("espresso", "milk")
        );

        assertEquals(
                List.of("espresso", "milk"),
                shift.unlockedIngredients()
        );

        shift.startNextCustomer();
        shift.startDrink("Latte", Temperature.HOT);

        shift.addIngredient("espresso");
        shift.addIngredient("milk");

        assertEquals(1, shift.currentDrink().ingredients().get("espresso"));
        assertEquals(1, shift.currentDrink().ingredients().get("milk"));

        assertThrows(IllegalArgumentException.class,
                () -> shift.addIngredient("vanilla"));

        assertFalse(shift.currentDrink().ingredients().containsKey("vanilla"));
    }

    @Test
    void cannotAddNullIngredient() {
        CafeShift shift = shiftWith("regular", 3);

        shift.startNextCustomer();
        shift.startDrink("Latte", Temperature.HOT);

        assertThrows(IllegalArgumentException.class,
                () -> shift.addIngredient(null));
    }

    @Test
    void unlockedIngredientsAreCaseInsensitive() {
        CafeShift shift = shiftWith("regular", 3);

        shift.startNextCustomer();
        shift.startDrink("Latte", Temperature.HOT);

        shift.addIngredient("ESPRESSO");

        assertEquals(1, shift.currentDrink().ingredients().get("espresso"));
    }
}
