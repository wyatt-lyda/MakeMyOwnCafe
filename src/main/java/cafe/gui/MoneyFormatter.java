package cafe.gui;

import java.util.Locale;

/** Turns an amount in cents into text like "$4.50". */
public final class MoneyFormatter {
    private MoneyFormatter() {
    }

    public static String format(int cents) {
        if (cents < 0) {
            throw new IllegalArgumentException("Money cannot be negative: " + cents);
        }

        int wholeDollars = cents / 100;
        int remainingCents = cents % 100;
        return String.format(Locale.US, "$%d.%02d", wholeDollars, remainingCents);
    }
}
