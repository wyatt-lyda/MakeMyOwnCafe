package cafe.game;

/** Totals for a finished shift. */
public record ShiftSummary(int customersServed, int totalScore, int totalEarnedCents) {

    /** Average score per customer, rounded down; 0 when nobody was served. */
    public int averageScore() {
        if (customersServed == 0) {
            return 0;
        }
        return totalScore / customersServed;
    }
}
