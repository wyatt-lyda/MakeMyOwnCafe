package cafe.gui;

import cafe.game.CafeShift;

import javax.swing.BorderFactory;
import java.awt.BorderLayout;

/** The playing screen: status bar on top, customer on the left, cup in the middle, buttons below. */
public final class GameScreen extends PolkaDotPanel {

    public GameScreen(CafeShift shift, CafeController controller) {
        setLayout(new BorderLayout(16, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        StatusBar statusBar = new StatusBar(shift);
        CustomerPanel customerPanel = new CustomerPanel();
        CupPanel cupPanel = new CupPanel();
        ControlPanel controlPanel = new ControlPanel(
                controller,
                shift.unlockedIngredients()
        );

        add(statusBar, BorderLayout.NORTH);
        add(customerPanel, BorderLayout.WEST);
        add(cupPanel, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);

        // Each view hears about every change to the shift (Observer pattern).
        shift.addListener(statusBar);
        shift.addListener(customerPanel);
        shift.addListener(cupPanel);
        shift.addListener(controlPanel);
    }
}
