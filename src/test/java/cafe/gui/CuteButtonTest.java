package cafe.gui;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

class CuteButtonTest {

    @Test
    void showsItsText() {
        assertEquals("Serve", new CuteButton("Serve").getText());
    }

    @Test
    void isNotHighlightedUntilTold() {
        CuteButton button = new CuteButton("Latte");

        assertFalse(button.isHighlighted());
        button.setHighlighted(true);
        assertTrue(button.isHighlighted());
    }

    @Test
    void disabledButtonsUseTheGrayTextColor() {
        CuteButton button = new CuteButton("Foam");

        button.setEnabled(false);
        assertEquals(CafeTheme.DISABLED_TEXT, button.getForeground());

        button.setEnabled(true);
        assertEquals(CafeTheme.COCOA_BROWN, button.getForeground());
    }

    @Test
    void clickingRunsTheActionListener() {
        CuteButton button = new CuteButton("Milk");
        int[] clicks = {0};
        button.addActionListener(event -> clicks[0]++);

        button.doClick();

        assertEquals(1, clicks[0]);
    }

    @Test
    void highlightedEnabledAndDisabledButtonsLookDifferent() {
        CuteButton normal = new CuteButton("Hot");
        CuteButton highlighted = new CuteButton("Hot");
        CuteButton disabled = new CuteButton("Hot");
        highlighted.setHighlighted(true);
        disabled.setEnabled(false);

        BufferedImage normalImage = PaintTestSupport.paint(normal, 90, 36);
        BufferedImage highlightedImage = PaintTestSupport.paint(highlighted, 90, 36);
        BufferedImage disabledImage = PaintTestSupport.paint(disabled, 90, 36);

        assertFalse(PaintTestSupport.sameImage(normalImage, highlightedImage));
        assertFalse(PaintTestSupport.sameImage(normalImage, disabledImage));
    }
}
