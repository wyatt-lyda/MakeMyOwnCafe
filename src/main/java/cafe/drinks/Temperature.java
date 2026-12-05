package cafe.drinks;

public enum Temperature {
    HOT("Hot"), ICED("Iced");

    private final String displayName;

    Temperature(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}