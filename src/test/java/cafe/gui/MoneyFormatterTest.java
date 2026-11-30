package cafe.gui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyFormatterTest {

    @Test
    void formatsWholeDollars() {
        assertEquals("$4.00", MoneyFormatter.format(400));
    }

    @Test
    void formatsDollarsAndCents() {
        assertEquals("$4.50", MoneyFormatter.format(450));
    }

    @Test
    void padsSingleDigitCents() {
        assertEquals("$0.05", MoneyFormatter.format(5));
    }

    @Test
    void formatsZero() {
        assertEquals("$0.00", MoneyFormatter.format(0));
    }

    @Test
    void rejectsNegativeAmounts() {
        assertThrows(IllegalArgumentException.class, () -> MoneyFormatter.format(-1));
    }
}
