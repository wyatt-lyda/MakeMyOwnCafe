package cafe.factory;

import cafe.customer.Customer;
import cafe.customer.CustomerSource;

import java.util.List;
import java.util.Random;

/** Picks a random customer type each time, using the Random it was given. But then also must consider what is available that day */
public final class RandomCustomerSource implements CustomerSource {
    private final Random random;
    private final List<String> customerTypes;

    public RandomCustomerSource(Random random) {
        this(random, CustomerFactory.availableCustomerTypes());
    }

    public RandomCustomerSource(Random random, List<String> customerTypes) {
        this.random = random;
        this.customerTypes = List.copyOf(customerTypes);
    }

    @Override
    public Customer nextCustomer() {
        int chosenIndex = random.nextInt(customerTypes.size());

        return CustomerFactory.create(customerTypes.get(chosenIndex));
    }
}