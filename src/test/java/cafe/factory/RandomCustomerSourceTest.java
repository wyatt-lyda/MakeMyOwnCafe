package cafe.factory;

import cafe.customer.Customer;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class RandomCustomerSourceTest {

    @Test
    void testRandomCustomerSource() {
        RandomCustomerSource source =
                new RandomCustomerSource(new Random(1));

        assertNotNull(source.nextCustomer());
    }

    @Test
    void testRestrictedCustomerTypes() {
        RandomCustomerSource source =
                new RandomCustomerSource(
                        new Random(1),
                        List.of("regular")
                );

        for (int i = 0; i < 10; i++) {
            Customer customer = source.nextCustomer();

            assertEquals(
                    CustomerFactory.create("regular").getOrder(),
                    customer.getOrder()
            );
        }
    }
}