package cafe.customer;

/**
 * Where the next customer comes from. The game asks this interface instead of a concrete
 * class, so tests can supply a fixed list of customers and the real game can pick randomly.
 */
public interface CustomerSource {
    Customer nextCustomer();
}
