package cafe.gui;

import cafe.factory.RandomCustomerSource;
import cafe.game.CafeGame;
import cafe.game.CafeShift;
import cafe.game.GameListener;
import cafe.game.ShiftSummary;
import cafe.scoring.Difficulty;
import cafe.game.CafeDayManager;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.CardLayout;
import java.util.Random;

/**
 * The main window. It owns the three screens (start, game, summary) and builds a fresh
 * model, controller and game screen each time a shift starts. This is the "glue" class
 * that wires the model, views and controller together.
 */
public final class CafeWindow extends JFrame {
    private static final String START_CARD = "start";
    private static final String GAME_CARD = "game";
    private static final String SUMMARY_CARD = "summary";
    private static final int SUMMARY_DELAY_MILLISECONDS = 1800;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private CafeDayManager dayManager = new CafeDayManager();
    private Difficulty currentDifficulty;

    private final SummaryScreen summaryScreen =
            new SummaryScreen(this::startNextDay);
    private GameScreen gameScreen;

    public CafeWindow() {
        super("Make My Own Cafe");

        cards.add(new StartScreen(this::startNewGame), START_CARD);
        cards.add(summaryScreen, SUMMARY_CARD);
        setContentPane(cards);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        showStartScreen();
    }

    private void showStartScreen() {
        cardLayout.show(cards, START_CARD);
    }

    private void startNewGame(Difficulty difficulty) {
        dayManager = new CafeDayManager();
        currentDifficulty = difficulty;
        startShift(difficulty);
    }

    private void startNextDay() {
        dayManager.nextDay();
        startShift(currentDifficulty);
    }

    private void startShift(Difficulty difficulty) {
        CafeGame game = new CafeGame(difficulty.createScoringStrategy());

        CafeShift shift = new CafeShift(
                game,
                new RandomCustomerSource(
                        new Random(),
                        dayManager.availableCustomerTypes()
                ),
                dayManager.customersForDay(),
                dayManager.unlockedIngredients()
        );

        setTitle("Make My Own Cafe - Day " + dayManager.currentDay());
        CafeController controller = new CafeController(shift);

        if (gameScreen != null) {
            cards.remove(gameScreen);
        }
        gameScreen = new GameScreen(shift, controller);
        cards.add(gameScreen, GAME_CARD);

        shift.addListener(new GameListener() {
            @Override
            public void shiftFinished(ShiftSummary summary) {
                showSummaryAfterDelay(summary);
            }
        });

        cards.revalidate();
        cardLayout.show(cards, GAME_CARD);
        controller.callNextCustomer();
    }

    /** Waits a moment so the player can see the last customer's reaction before the summary appears. */
    private void showSummaryAfterDelay(ShiftSummary summary) {
        Timer delayTimer = new Timer(SUMMARY_DELAY_MILLISECONDS, event -> {
            summaryScreen.showSummary(summary);
            cardLayout.show(cards, SUMMARY_CARD);
        });
        delayTimer.setRepeats(false);
        delayTimer.start();
    }
}
