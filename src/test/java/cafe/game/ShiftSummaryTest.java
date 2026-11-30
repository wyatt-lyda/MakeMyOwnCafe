package cafe.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShiftSummaryTest {

    @Test
    void averageScoreIsZeroWhenNobodyWasServed() {
        assertEquals(0, new ShiftSummary(0, 0, 0).averageScore());
    }

    @Test
    void averageScoreDividesTheTotalByTheCustomerCount() {
        assertEquals(75, new ShiftSummary(4, 300, 1200).averageScore());
    }

    @Test
    void averageScoreRoundsDown() {
        assertEquals(66, new ShiftSummary(3, 199, 900).averageScore());
    }
}
