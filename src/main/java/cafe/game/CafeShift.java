package cafe.game;

import cafe.customer.Customer;
import cafe.customer.CustomerSource;
import cafe.drinks.Drink;
import cafe.drinks.Order;
import cafe.drinks.Temperature;
import cafe.factory.DrinkFactory;
import cafe.factory.IngredientFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * One work shift: a fixed number of customers, one after another.
 *
 * This is the MODEL of the game and the SUBJECT of the Observer pattern. It keeps the
 * current customer, the cup being made and the running totals, and it tells every
 * registered {@link GameListener} whenever something changes. It knows nothing about Swing.
 */
public final class CafeShift {
    private final CafeGame game;
    private final CustomerSource customerSource;
    private final int customersInShift;
    private final List<GameListener> listeners = new ArrayList<>();
    private final List<String> unlockedIngredients;

    private Customer currentCustomer;
    private Drink currentDrink;
    private int customersServed;
    private int totalScore;
    private int totalEarnedCents;


    public CafeShift(CafeGame game, CustomerSource customerSource,
                     int customersInShift) {
        this(game, customerSource, customersInShift,
                IngredientFactory.availableIngredients());
    }

    public CafeShift(CafeGame game, CustomerSource customerSource,
                     int customersInShift,
                     List<String> unlockedIngredients) {
        if (customersInShift < 1) {
            throw new IllegalArgumentException(
                    "A shift needs at least one customer");
        }

        this.game = game;
        this.customerSource = customerSource;
        this.customersInShift = customersInShift;
        this.unlockedIngredients = List.copyOf(unlockedIngredients);
    }

    // ---------------------------------------------------------------- observers

    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    public void removeListener(GameListener listener) {
        listeners.remove(listener);
    }

    // ---------------------------------------------------------------- player actions

    /** The next customer walks up. Only allowed when nobody is waiting and the shift is not over. */
    public void startNextCustomer() {
        if (isShiftOver()) {
            throw new IllegalStateException("The shift is over");
        }
        if (currentCustomer != null) {
            throw new IllegalStateException("Serve the current customer first");
        }

        currentCustomer = customerSource.nextCustomer();
        currentDrink = null;

        for (GameListener listener : List.copyOf(listeners)) {
            listener.customerArrived(currentCustomer);
        }
    }

    /** Puts a fresh, empty cup on the counter (also used to start over). */
    public void startDrink(String drinkType, Temperature temperature) {
        requireCustomer();

        currentDrink = DrinkFactory.createEmptyDrink(drinkType, temperature);
        notifyDrinkChanged();
    }

    /** Adds one unit of the named ingredient to the cup. */
    public void addIngredient(String ingredientName) {
        requireDrink();

        if (ingredientName == null ||
                !unlockedIngredients.contains(
                        ingredientName.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException(
                    "Ingredient is unavailable: " + ingredientName);
        }

        currentDrink = IngredientFactory.addIngredient(
                ingredientName, currentDrink);

        notifyDrinkChanged();
    }

    /** Hands the cup to the customer, scores it and pays the player. */
    public ServeResult serveDrink() {
        requireDrink();

        Order order = currentCustomer.getOrder();
        int score = game.submit(order, currentDrink);
        int earnedCents = menuPriceCents(order) * score / 100;
        ServeResult result = new ServeResult(currentCustomer, currentDrink, score, earnedCents);

        customersServed++;
        totalScore += score;
        totalEarnedCents += earnedCents;
        currentCustomer = null;
        currentDrink = null;

        for (GameListener listener : List.copyOf(listeners)) {
            listener.drinkServed(result);
        }
        if (isShiftOver()) {
            ShiftSummary summary = summary();
            for (GameListener listener : List.copyOf(listeners)) {
                listener.shiftFinished(summary);
            }
        }
        return result;
    }

    // ---------------------------------------------------------------- queries (views read these)

    public List<String> unlockedIngredients() {
        return unlockedIngredients;
    }

    public boolean isShiftOver() {
        return customersServed >= customersInShift;
    }

    public Customer currentCustomer() {
        return currentCustomer;
    }

    public Drink currentDrink() {
        return currentDrink;
    }

    public int customersServed() {
        return customersServed;
    }

    public int customersRemaining() {
        return customersInShift - customersServed;
    }

    public int totalEarnedCents() {
        return totalEarnedCents;
    }

    public ShiftSummary summary() {
        return new ShiftSummary(customersServed, totalScore, totalEarnedCents);
    }

    // ---------------------------------------------------------------- helpers

    /** The customer pays the menu price of the drink they ORDERED, scaled by how good it was. */
    private int menuPriceCents(Order order) {
        Drink orderedDrink = DrinkFactory.createEmptyDrink(order.drinkType(), order.temperature());
        return orderedDrink.basePriceCents();
    }

    private void notifyDrinkChanged() {
        for (GameListener listener : List.copyOf(listeners)) {
            listener.drinkChanged(currentDrink);
        }
    }

    private void requireCustomer() {
        if (currentCustomer == null) {
            throw new IllegalStateException("No customer is waiting");
        }
    }

    private void requireDrink() {
        requireCustomer();
        if (currentDrink == null) {
            throw new IllegalStateException("Start a drink first");
        }
    }
}
