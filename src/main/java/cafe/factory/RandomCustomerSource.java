package cafe.factory;

import cafe.customer.Customer;
import cafe.customer.CustomerSource;

import java.util.List;
import java.util.Random;

/** Picks a random customer type each time, using the Random it was given. */
public final class RandomCustomerSource implements CustomerSource {
    private final Random random;

    public RandomCustomerSource(Random random) {
        this.random = random;
    }

    @Override
    public Customer nextCustomer() {
        List<String> customerTypes = CustomerFactory.availableCustomerTypes();
        int chosenIndex = random.nextInt(customerTypes.size());

        return CustomerFactory.create(customerTypes.get(chosenIndex));
    }
}
