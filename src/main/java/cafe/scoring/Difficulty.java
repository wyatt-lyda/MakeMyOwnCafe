package cafe.scoring;

/** The difficulty levels the player can pick; each one is played with a different scoring strategy. */
public enum Difficulty {
    COZY("Cozy", "Close counts! Nearly-right drinks still earn partial credit."),
    BARISTA("Barista", "Every ingredient amount has to be exactly right.");

    private final String displayName;
    private final String description;

    Difficulty(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String displayName() {
        return displayName;
    }

    public String description() {
        return description;
    }

    public ScoringStrategy createScoringStrategy() {
        return switch (this) {
            case COZY -> new PartialCreditScoringStrategy();
            case BARISTA -> new RecipeScoringStrategy();
        };
    }
}
