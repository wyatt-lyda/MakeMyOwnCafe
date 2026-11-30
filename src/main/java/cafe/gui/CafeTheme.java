package cafe.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.io.InputStream;

/**
 * Every color and font the game uses, in one place, so the whole look can be changed here.
 *
 * To use a rounder, cuter font (for example Fredoka from Google Fonts), put the .ttf file at
 * src/main/resources/fonts/Fredoka-Medium.ttf. If the file is missing the game falls back
 * to the standard sans-serif font.
 */
public final class CafeTheme {
    // ---------------------------------------------------------------- colors
    public static final Color CREAM = new Color(0xFFF6EC);
    public static final Color POLKA_DOT_PINK = new Color(255, 205, 220, 90);
    public static final Color PINK = new Color(0xFFB7CB);
    public static final Color PINK_HOVER = new Color(0xFF9FBB);
    public static final Color MINT = new Color(0xB8EBD0);
    public static final Color MINT_DARK = new Color(0x8FD9B6);
    public static final Color DISABLED_FILL = new Color(0xE8DEDA);
    public static final Color DISABLED_TEXT = new Color(0xA8978F);
    public static final Color COCOA_BROWN = new Color(0x6B4234);
    public static final Color SOFT_WHITE = new Color(0xFFFDFA);
    public static final Color CARD_FILL = new Color(255, 255, 255, 200);

    // ---------------------------------------------------------------- fonts
    private static final String CUTE_FONT_RESOURCE = "/fonts/Fredoka-Medium.ttf";
    private static final Font BASE_FONT = loadBaseFont();

    public static final Font TITLE_FONT = font(Font.BOLD, 44f);
    public static final Font HEADING_FONT = font(Font.BOLD, 19f);
    public static final Font BODY_FONT = font(Font.PLAIN, 15f);
    public static final Font BUTTON_FONT = font(Font.BOLD, 14f);
    public static final Font SMALL_FONT = font(Font.PLAIN, 13f);

    private static final int CARD_CORNER_DIAMETER = 36;

    private CafeTheme() {
    }

    public static Font font(int style, float size) {
        return BASE_FONT.deriveFont(style, size);
    }

    private static Font loadBaseFont() {
        try (InputStream fontStream = CafeTheme.class.getResourceAsStream(CUTE_FONT_RESOURCE)) {
            if (fontStream != null) {
                return Font.createFont(Font.TRUETYPE_FONT, fontStream);
            }
        } catch (FontFormatException | IOException exception) {
            System.err.println("Could not load " + CUTE_FONT_RESOURCE + ", using the default font: " + exception);
        }
        return new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    }

    /** The color a drink ingredient is drawn with inside the cup. */
    public static Color colorOfIngredient(String ingredientName) {
        return switch (ingredientName) {
            case "espresso" -> new Color(0x5A3825);
            case "chocolate" -> new Color(0x7B4B33);
            case "caramel" -> new Color(0xD99A4E);
            case "vanilla" -> new Color(0xF3E2A9);
            case "milk" -> new Color(0xFFEBD6);
            case "foam" -> new Color(0xFFFFFF);
            default -> new Color(0xCCCCCC);
        };
    }

    public static void enableSmoothDrawing(Graphics2D graphics) {
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    /** The rounded rectangle that panels use as their card background. */
    public static Shape cardShape(int width, int height) {
        return new RoundRectangle2D.Double(4, 4, width - 8, height - 8, CARD_CORNER_DIAMETER, CARD_CORNER_DIAMETER);
    }

    public static void paintCardFill(Graphics2D graphics, int width, int height) {
        graphics.setColor(CARD_FILL);
        graphics.fill(cardShape(width, height));
    }

    public static void paintCardBorder(Graphics2D graphics, int width, int height) {
        graphics.setColor(PINK);
        graphics.setStroke(new BasicStroke(3f));
        graphics.draw(cardShape(width, height));
    }

    /** Draws the soft white rounded card that panels use as their background. */
    public static void paintCard(Graphics2D graphics, int width, int height) {
        paintCardFill(graphics, width, height);
        paintCardBorder(graphics, width, height);
    }
}
