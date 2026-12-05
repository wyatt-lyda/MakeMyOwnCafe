package cafe.game;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CafeDayManagerTest {

    @Test
    void testStartingDay() {
        CafeDayManager manager = new CafeDayManager();

        assertEquals(1, manager.currentDay());
        assertEquals(3, manager.customersForDay());
    }

    @Test
    void testNextDay() {
        CafeDayManager manager = new CafeDayManager();

        manager.nextDay();

        assertEquals(2, manager.currentDay());
        assertEquals(4, manager.customersForDay());
    }

    @Test
    void testMaximumCustomers() {
        CafeDayManager manager = new CafeDayManager();

        for (int i = 0; i < 10; i++) {
            manager.nextDay();
        }

        assertEquals(11, manager.currentDay());
        assertEquals(7, manager.customersForDay());
    }

    @Test
    void testUnlockedIngredients() {
        CafeDayManager manager = new CafeDayManager();

        assertEquals(
                List.of("espresso", "milk"),
                manager.unlockedIngredients()
        );

        manager.nextDay();

        assertEquals(
                List.of("espresso", "milk", "vanilla"),
                manager.unlockedIngredients()
        );

        manager.nextDay();

        assertEquals(
                List.of("espresso", "milk", "vanilla",
                        "chocolate"),
                manager.unlockedIngredients()
        );

        manager.nextDay();

        assertEquals(
                List.of("espresso", "milk", "vanilla",
                        "chocolate", "caramel", "foam"),
                manager.unlockedIngredients()
        );
    }

    @Test
    void testAvailableCustomerTypes() {
        CafeDayManager manager = new CafeDayManager();

        assertEquals(
                List.of("regular"),
                manager.availableCustomerTypes()
        );

        manager.nextDay();

        assertEquals(
                List.of("regular", "vanilla"),
                manager.availableCustomerTypes()
        );

        manager.nextDay();

        assertEquals(
                List.of("regular", "vanilla", "mocha", "double"),
                manager.availableCustomerTypes()
        );

        manager.nextDay();

        assertEquals(
                List.of("regular", "vanilla", "mocha",
                        "double", "caramel", "sweet"),
                manager.availableCustomerTypes()
        );
    }
}