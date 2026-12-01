package cafe.gui;

import cafe.customer.Customer;
import cafe.drinks.Drink;
import cafe.drinks.Temperature;
import cafe.factory.DrinkFactory;
import cafe.factory.IngredientFactory;
import cafe.game.GameListener;
import cafe.game.ServeResult;
import cafe.game.ShiftSummary;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

/**
 * VIEW + input: the row of buttons the player clicks. Clicks are handed to the
 * {@link CafeController}; the buttons enable, disable and highlight themselves by listening
 * to the shift.
 */
public final class ControlPanel extends JPanel implements GameListener {
    private final Map<String, CuteButton> drinkTypeButtons = new LinkedHashMap<>();
    private final Map<Temperature, CuteButton> temperatureButtons = new EnumMap<>(Temperature.class);
    private final Map<String, CuteButton> ingredientButtons = new LinkedHashMap<>();
    private final CuteButton serveButton = new CuteButton("Serve drink");
    private final CuteButton startOverButton = new CuteButton("New cup");
    private final CuteButton nextCustomerButton = new CuteButton("Next customer");
    private final List<String> unlockedIngredients;

    public ControlPanel(CafeController controller) {
        this(controller, IngredientFactory.availableIngredients());
    }

    public ControlPanel(CafeController controller,
                        List<String> unlockedIngredients) {
        this.unlockedIngredients = List.copyOf(unlockedIngredients);

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        add(createCupRow(controller));
        add(createIngredientRow(controller));
        add(createActionRow(controller));

        setMakingControlsEnabled(false);
        nextCustomerButton.setEnabled(false);
    }

    // ---------------------------------------------------------------- building the rows

    private JPanel createCupRow(CafeController controller) {
        JPanel row = createRow("Cup:");

        for (String drinkType : DrinkFactory.availableDrinkTypes()) {
            CuteButton button = new CuteButton(drinkType);
            button.addActionListener(event -> controller.chooseDrinkType(drinkType));
            drinkTypeButtons.put(drinkType, button);
            row.add(button);
        }

        row.add(new JLabel("   "));
        for (Temperature temperature : Temperature.values()) {
            CuteButton button = new CuteButton(temperature == Temperature.HOT ? "Hot" : "Iced");
            button.addActionListener(event -> controller.chooseTemperature(temperature));
            temperatureButtons.put(temperature, button);
            row.add(button);
        }
        return row;
    }

    private JPanel createIngredientRow(CafeController controller) {
        JPanel row = createRow("Add:");

        for (String ingredientName : IngredientFactory.availableIngredients()) {
            CuteButton button = new CuteButton(capitalize(ingredientName));

            if (!unlockedIngredients.contains(ingredientName)) {
                button.setText(capitalize(ingredientName) + " (Locked)");
                button.setToolTipText("Unlocks on a later day");
            }

            button.addActionListener(
                    event -> controller.addIngredient(ingredientName));

            ingredientButtons.put(ingredientName, button);
            row.add(button);
        }

        return row;
    }

    private JPanel createActionRow(CafeController controller) {
        JPanel row = createRow("");

        startOverButton.addActionListener(event -> controller.startCupOver());
        serveButton.addActionListener(event -> controller.serveDrink());
        nextCustomerButton.addActionListener(event -> controller.callNextCustomer());

        row.add(startOverButton);
        row.add(serveButton);
        row.add(nextCustomerButton);
        return row;
    }

    private JPanel createRow(String labelText) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        row.setOpaque(false);

        if (!labelText.isEmpty()) {
            JLabel label = new JLabel(labelText);
            label.setFont(CafeTheme.HEADING_FONT);
            label.setForeground(CafeTheme.COCOA_BROWN);
            row.add(label);
        }
        return row;
    }

    private static String capitalize(String word) {
        return word.substring(0, 1).toUpperCase() + word.substring(1);
    }

    // ---------------------------------------------------------------- observer events

    @Override
    public void customerArrived(Customer customer) {
        nextCustomerButton.setEnabled(false);
    }

    @Override
    public void drinkChanged(Drink drink) {
        setMakingControlsEnabled(true);
        highlightSelection(drink);
    }

    @Override
    public void drinkServed(ServeResult result) {
        setMakingControlsEnabled(false);
        nextCustomerButton.setEnabled(true);
    }

    @Override
    public void shiftFinished(ShiftSummary summary) {
        setMakingControlsEnabled(false);
        nextCustomerButton.setEnabled(false);
    }

    private void setMakingControlsEnabled(boolean enabled) {
        for (CuteButton button : drinkTypeButtons.values()) {
            button.setEnabled(enabled);
        }
        for (CuteButton button : temperatureButtons.values()) {
            button.setEnabled(enabled);
        }
        for (Map.Entry<String, CuteButton> entry
                : ingredientButtons.entrySet()) {

            entry.getValue().setEnabled(
                    enabled && unlockedIngredients.contains(entry.getKey())
            );
        }
        serveButton.setEnabled(enabled);
        startOverButton.setEnabled(enabled);
    }

    private void highlightSelection(Drink drink) {
        for (Map.Entry<String, CuteButton> entry : drinkTypeButtons.entrySet()) {
            entry.getValue().setHighlighted(entry.getKey().equalsIgnoreCase(drink.name()));
        }
        for (Map.Entry<Temperature, CuteButton> entry : temperatureButtons.entrySet()) {
            entry.getValue().setHighlighted(entry.getKey() == drink.temperature());
        }
    }

    // ---------------------------------------------------------------- queries for tests

    boolean isServeEnabled() {
        return serveButton.isEnabled();
    }

    boolean isNextCustomerEnabled() {
        return nextCustomerButton.isEnabled();
    }

    boolean isIngredientEnabled(String ingredientName) {
        return ingredientButtons.get(ingredientName).isEnabled();
    }

    boolean isDrinkTypeHighlighted(String drinkType) {
        return drinkTypeButtons.get(drinkType).isHighlighted();
    }

    boolean isTemperatureHighlighted(Temperature temperature) {
        return temperatureButtons.get(temperature).isHighlighted();
    }

    CuteButton ingredientButton(String ingredientName) {
        return ingredientButtons.get(ingredientName);
    }

    CuteButton serveButton() {
        return serveButton;
    }

    CuteButton nextCustomerButton() {
        return nextCustomerButton;
    }
}
