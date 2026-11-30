package cafe.gui;

import cafe.customer.CustomerSource;
import cafe.factory.CustomerFactory;
import cafe.game.CafeGame;
import cafe.game.CafeShift;
import cafe.game.ShiftSummary;
import cafe.scoring.Difficulty;
import cafe.scoring.RecipeScoringStrategy;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScreensTest {

    // ---------------------------------------------------------------- start screen

    @Test
    void clickingEachDifficultyButtonReportsThatDifficulty() {
        List<Difficulty> chosen = new ArrayList<>();
        StartScreen startScreen = new StartScreen(chosen::add);

        startScreen.clickDifficultyButton(Difficulty.COZY);
        startScreen.clickDifficultyButton(Difficulty.BARISTA);

        assertEquals(List.of(Difficulty.COZY, Difficulty.BARISTA), chosen);
    }

    @Test
    void startScreenIsDrawn() {
        BufferedImage image = PaintTestSupport.paint(new StartScreen(difficulty -> { }), 800, 600);

        assertTrue(PaintTestSupport.countPixelsDifferentFrom(image, Color.WHITE) > 0);
    }

    // ---------------------------------------------------------------- summary screen

    @Test
    void starRatingFollowsTheAverageScore() {
        assertEquals(1, SummaryScreen.starsFor(0));
        assertEquals(1, SummaryScreen.starsFor(59));
        assertEquals(2, SummaryScreen.starsFor(60));
        assertEquals(2, SummaryScreen.starsFor(84));
        assertEquals(3, SummaryScreen.starsFor(85));
        assertEquals(3, SummaryScreen.starsFor(100));
    }

    @Test
    void summaryShowsTheShiftTotals() {
        SummaryScreen summaryScreen = new SummaryScreen(() -> { });

        summaryScreen.showSummary(new ShiftSummary(4, 360, 1800));

        assertEquals(
                "Customers served: 4\nAverage score: 90 / 100\nTotal earned: $18.00\nRating: 3 out of 3 stars",
                summaryScreen.summaryText()
        );
    }

    @Test
    void clickingPlayAgainRunsTheCallback() {
        int[] timesPlayedAgain = {0};
        SummaryScreen summaryScreen = new SummaryScreen(() -> timesPlayedAgain[0]++);

        summaryScreen.clickPlayAgainButton();

        assertEquals(1, timesPlayedAgain[0]);
    }

    @Test
    void summaryScreenIsDrawn() {
        SummaryScreen summaryScreen = new SummaryScreen(() -> { });
        summaryScreen.showSummary(new ShiftSummary(1, 100, 450));

        BufferedImage image = PaintTestSupport.paint(summaryScreen, 800, 600);

        assertTrue(PaintTestSupport.countPixelsDifferentFrom(image, Color.WHITE) > 0);
    }

    // ---------------------------------------------------------------- game screen

    @Test
    void gameScreenWiresTheViewsToTheShift() {
        CustomerSource regularCustomers = () -> CustomerFactory.create("regular");
        CafeShift shift = new CafeShift(new CafeGame(new RecipeScoringStrategy()), regularCustomers, 2);
        CafeController controller = new CafeController(shift);
        GameScreen gameScreen = new GameScreen(shift, controller);

        controller.callNextCustomer();

        StatusBar statusBar = PaintTestSupport.findFirst(gameScreen, StatusBar.class);
        assertNotNull(statusBar);
        assertEquals("Make Alex's drink!", statusBar.messageText());
        assertNotNull(PaintTestSupport.findFirst(gameScreen, CustomerPanel.class));
        assertNotNull(PaintTestSupport.findFirst(gameScreen, CupPanel.class));
        assertNotNull(PaintTestSupport.findFirst(gameScreen, ControlPanel.class));
    }

    @Test
    void gameScreenIsDrawnMidGame() {
        CustomerSource regularCustomers = () -> CustomerFactory.create("regular");
        CafeShift shift = new CafeShift(
                new CafeGame(Difficulty.COZY.createScoringStrategy()), regularCustomers, 2);
        CafeController controller = new CafeController(shift);
        GameScreen gameScreen = new GameScreen(shift, controller);
        controller.callNextCustomer();
        controller.addIngredient("espresso");

        BufferedImage image = PaintTestSupport.paint(gameScreen, 1000, 700);

        assertTrue(PaintTestSupport.countPixelsDifferentFrom(image, Color.WHITE) > 0);
    }
}
