package cafe.factory;

import cafe.customer.Customer;
import cafe.drinks.Order;
import cafe.drinks.Temperature;

import java.util.List;
import java.util.Map;

public final class CustomerFactory {
    private static final List<String> AVAILABLE_CUSTOMER_TYPES =
            List.of("regular", "vanilla", "mocha", "caramel", "sweet", "double");

    private CustomerFactory() {
    }

    /** Every customer type that {@link #create(String)} understands. */
    public static List<String> availableCustomerTypes() {
        return AVAILABLE_CUSTOMER_TYPES;
    }

    public static Customer create(String type) {
        if (type == null) {
            throw new IllegalArgumentException("Customer type cannot be null");
        }

        return switch (type.toLowerCase()) {
            case "regular" -> new Customer(
                    "Alex",
                    new Order(
                            "Latte",
                            Temperature.HOT,
                            Map.of("espresso", 1, "milk", 2)
                    )
            );

            case "vanilla" -> new Customer(
                    "Sam",
                    new Order(
                            "Latte",
                            Temperature.ICED,
                            Map.of("espresso", 1, "milk", 2, "vanilla", 1)
                    )
            );

            case "mocha" -> new Customer(
                    "Jamie",
                    new Order(
                            "Mocha",
                            Temperature.HOT,
                            Map.of("espresso", 1, "milk", 1, "chocolate", 1)
                    )
            );

            case "caramel" -> new Customer(
                    "Riley",
                    new Order(
                            "Cappuccino",
                            Temperature.ICED,
                            Map.of("espresso", 1, "milk", 1, "foam", 1, "caramel", 1)
                    )
            );

            case "sweet" -> new Customer(
                    "Morgan",
                    new Order(
                            "Latte",
                            Temperature.HOT,
                            Map.of("espresso", 2, "milk", 2, "vanilla", 1, "caramel", 1)
                    )
            );

            case "double" -> new Customer(
                    "Casey",
                    new Order(
                            "Mocha",
                            Temperature.ICED,
                            Map.of("espresso", 2, "milk", 1, "chocolate", 2)
                    )
            );

            default -> throw new IllegalArgumentException(
                    "Unknown customer type: " + type
            );
        };
    }
}
