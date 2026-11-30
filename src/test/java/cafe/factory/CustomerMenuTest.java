package cafe.factory;

import cafe.customer.Customer;
import cafe.customer.CustomerSource;
import cafe.drinks.Drink;
import cafe.drinks.Latte;
import cafe.drinks.Temperature;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class CustomerMenuTest {

    @Test
    void everyCustomerTypeCanBeCreated() {
        for (String customerType : CustomerFactory.availableCustomerTypes()) {
            Customer customer = CustomerFactory.create(customerType);

            assertNotNull(customer.getName());
            assertNotNull(customer.getOrder());
        }
    }

    @Test
    void everyOrderUsesADrinkAndIngredientsThePlayerCanMake() {
        for (String customerType : CustomerFactory.availableCustomerTypes()) {
            Customer customer = CustomerFactory.create(customerType);

            assertTrue(
                    DrinkFactory.availableDrinkTypes().contains(customer.getOrder().drinkType()),
                    customerType + " orders a drink that is not on the menu"
            );
            for (String ingredientName : customer.getOrder().ingredients().keySet()) {
                assertTrue(
                        IngredientFactory.availableIngredients().contains(ingredientName),
                        customerType + " asks for an ingredient the player cannot add"
                );
            }
        }
    }

    @Test
    void mochaCustomerWantsAHotMochaWithChocolate() {
        Customer customer = CustomerFactory.create("mocha");

        assertEquals("Jamie", customer.getName());
        assertEquals("Mocha", customer.getOrder().drinkType());
        assertEquals(Temperature.HOT, customer.getOrder().temperature());
        assertEquals(
                Map.of("espresso", 1, "milk", 1, "chocolate", 1),
                customer.getOrder().ingredients()
        );
    }

    @Test
    void everyOrderCanBeMadeExactlyWithTheIngredientFactory() {
        for (String customerType : CustomerFactory.availableCustomerTypes()) {
            Customer customer = CustomerFactory.create(customerType);
            Drink drink = DrinkFactory.createEmptyDrink(
                    customer.getOrder().drinkType(), customer.getOrder().temperature());

            for (Map.Entry<String, Integer> ingredient : customer.getOrder().ingredients().entrySet()) {
                for (int unit = 0; unit < ingredient.getValue(); unit++) {
                    drink = IngredientFactory.addIngredient(ingredient.getKey(), drink);
                }
            }

            assertEquals(customer.getOrder().ingredients(), drink.ingredients());
        }
    }

    @Test
    void randomSourcePicksTheCustomerTypeAtTheRandomIndex() {
        Random alwaysSecondIndex = new Random() {
            @Override
            public int nextInt(int bound) {
                return 1;
            }
        };
        CustomerSource source = new RandomCustomerSource(alwaysSecondIndex);

        Customer customer = source.nextCustomer();

        assertEquals("Sam", customer.getName());
    }

    @Test
    void randomSourceWithARealRandomAlwaysGivesAValidCustomer() {
        CustomerSource source = new RandomCustomerSource(new Random(12345));

        for (int customerNumber = 0; customerNumber < 50; customerNumber++) {
            assertNotNull(source.nextCustomer().getOrder());
        }
    }

    @Test
    void latteStillExistsAsABaseDrinkForCustomers() {
        assertInstanceOf(Latte.class,
                DrinkFactory.createEmptyDrink(CustomerFactory.create("regular").getOrder().drinkType(), Temperature.HOT));
    }
}
