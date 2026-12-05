package cafe.scoring;

/** How the 100 points of a drink are shared out. Both scoring strategies use the same split. */
final class ScoreWeights {
    static final int DRINK_TYPE_POINTS = 40;
    static final int TEMPERATURE_POINTS = 20;
    static final int INGREDIENT_POINTS = 40;
    static final int PERFECT_SCORE = 100;

    private ScoreWeights() {
    }
}