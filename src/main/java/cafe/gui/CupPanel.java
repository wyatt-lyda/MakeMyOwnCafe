package cafe.gui;

import cafe.drinks.Drink;
import cafe.drinks.Temperature;
import cafe.game.GameListener;
import cafe.game.ServeResult;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * VIEW: draws the cup the player is making. Each ingredient is a colored layer whose height
 * grows with the amount added; hot drinks get steam and a handle, iced drinks get ice and a straw.
 */
public final class CupPanel extends JPanel implements GameListener {

    /** Bottom layer first. Ingredients not in this list are drawn at the very bottom. */
    static final List<String> LAYER_ORDER =
            List.of("espresso", "chocolate", "caramel", "vanilla", "milk", "foam");

    private static final int UNITS_THAT_FILL_THE_CUP = 8;
    private static final int MAXIMUM_CUP_WIDTH = 190;
    private static final int MINIMUM_CUP_WIDTH = 60;

    private Drink drink;   // null while there is no cup on the counter

    public CupPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(340, 440));
    }

    // ---------------------------------------------------------------- observer events

    @Override
    public void drinkChanged(Drink changedDrink) {
        drink = changedDrink;
        repaint();
    }

    @Override
    public void drinkServed(ServeResult result) {
        drink = null;
        repaint();
    }

    // ---------------------------------------------------------------- text helpers (tested without drawing)

    static List<String> ingredientsInLayerOrder(Map<String, Integer> ingredients) {
        List<String> names = new ArrayList<>(ingredients.keySet());
        names.sort(Comparator.comparingInt(name -> LAYER_ORDER.indexOf(name)));
        return names;
    }

    static String describeDrink(Drink drink) {
        String temperatureWord = drink.temperature() == Temperature.HOT ? "Hot" : "Iced";
        return temperatureWord + " " + drink.name();
    }

    static String describeIngredients(Drink drink) {
        if (drink.ingredients().isEmpty()) {
            return "empty cup";
        }

        List<String> parts = new ArrayList<>();
        for (String name : ingredientsInLayerOrder(drink.ingredients())) {
            parts.add(name + " x" + drink.ingredients().get(name));
        }
        return String.join(", ", parts);
    }

    // ---------------------------------------------------------------- drawing

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            CafeTheme.enableSmoothDrawing(g2);
            CafeTheme.paintCard(g2, getWidth(), getHeight());

            CupShape cup = CupShape.fitInside(getWidth(), getHeight());
            if (drink == null) {
                drawEmptyPlaceholder(g2, cup);
            } else {
                drawCup(g2, cup, drink);
            }
        } finally {
            g2.dispose();
        }
    }

    private void drawEmptyPlaceholder(Graphics2D g2, CupShape cup) {
        float[] dashPattern = {8f, 8f};
        g2.setColor(CafeTheme.PINK);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0f, dashPattern, 0f));
        g2.draw(cup.outline());

        g2.setColor(CafeTheme.COCOA_BROWN);
        g2.setFont(CafeTheme.BODY_FONT);
        drawCenteredText(g2, "Your cup goes here", cup.centerX(), cup.top() + cup.height() / 2);
    }

    private void drawCup(Graphics2D g2, CupShape cup, Drink drinkToDraw) {
        boolean isHot = drinkToDraw.temperature() == Temperature.HOT;

        drawSaucer(g2, cup);
        if (isHot) {
            drawHandle(g2, cup);
        }
        drawLiquidLayers(g2, cup, drinkToDraw);
        if (!isHot) {
            drawIceAndStraw(g2, cup);
        }

        g2.setColor(CafeTheme.COCOA_BROWN);
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(cup.outline());

        if (isHot) {
            drawSteam(g2, cup);
        }

        g2.setColor(CafeTheme.COCOA_BROWN);
        g2.setFont(CafeTheme.HEADING_FONT);
        drawCenteredText(g2, describeDrink(drinkToDraw), cup.centerX(), cup.bottom() + 52);
        g2.setFont(CafeTheme.SMALL_FONT);
        drawCenteredText(g2, describeIngredients(drinkToDraw), cup.centerX(), cup.bottom() + 74);
    }

    private void drawSaucer(Graphics2D g2, CupShape cup) {
        g2.setColor(CafeTheme.PINK);
        g2.fillOval(cup.left() - 22, cup.bottom() - 8, cup.width() + 44, 24);
        g2.setColor(CafeTheme.COCOA_BROWN);
        g2.setStroke(new BasicStroke(3f));
        g2.drawOval(cup.left() - 22, cup.bottom() - 8, cup.width() + 44, 24);
    }

    private void drawHandle(Graphics2D g2, CupShape cup) {
        int handleLeft = cup.left() + cup.width() - 22;
        int handleTop = cup.top() + cup.height() / 6;
        int handleWidth = 58;
        int handleHeight = cup.height() / 2;

        g2.setColor(CafeTheme.COCOA_BROWN);
        g2.setStroke(new BasicStroke(13f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(handleLeft, handleTop, handleWidth, handleHeight, -90, 180);
        g2.setColor(CafeTheme.PINK);
        g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(handleLeft, handleTop, handleWidth, handleHeight, -90, 180);
    }

    private void drawLiquidLayers(Graphics2D g2, CupShape cup, Drink drinkToDraw) {
        g2.setColor(CafeTheme.SOFT_WHITE);
        g2.fill(cup.outline());

        Shape previousClip = g2.getClip();
        g2.setClip(cup.outline());

        int totalUnits = 0;
        for (int amount : drinkToDraw.ingredients().values()) {
            totalUnits += amount;
        }
        int unitsThatFit = Math.max(totalUnits, UNITS_THAT_FILL_THE_CUP);
        double heightOfOneUnit = (double) cup.height() / unitsThatFit;

        double layerBottom = cup.bottom();
        for (String ingredientName : ingredientsInLayerOrder(drinkToDraw.ingredients())) {
            double layerHeight = heightOfOneUnit * drinkToDraw.ingredients().get(ingredientName);
            g2.setColor(CafeTheme.colorOfIngredient(ingredientName));
            g2.fill(new Rectangle2D.Double(cup.left(), layerBottom - layerHeight, cup.width(), layerHeight));
            drawLayerTopLine(g2, cup, layerBottom - layerHeight);
            layerBottom -= layerHeight;
        }

        g2.setClip(previousClip);
    }

    private void drawLayerTopLine(Graphics2D g2, CupShape cup, double lineY) {
        g2.setColor(new Color(107, 66, 52, 70));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new Line2D.Double(cup.left(), lineY, cup.left() + cup.width(), lineY));
    }

    private void drawIceAndStraw(Graphics2D g2, CupShape cup) {
        g2.setColor(CafeTheme.PINK);
        g2.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cup.left() + cup.width() * 62 / 100, cup.top() - 38,
                cup.left() + cup.width() * 46 / 100, cup.bottom() - 24);

        int[][] iceCubeOffsets = {{18, 10}, {52, 24}, {34, 48}};
        for (int[] offset : iceCubeOffsets) {
            int cubeLeft = cup.left() + cup.width() * offset[0] / 100;
            int cubeTop = cup.top() + offset[1];
            g2.setColor(new Color(225, 243, 255, 200));
            g2.fillRoundRect(cubeLeft, cubeTop, 28, 28, 9, 9);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(cubeLeft, cubeTop, 28, 28, 9, 9);
        }
    }

    private void drawSteam(Graphics2D g2, CupShape cup) {
        g2.setColor(new Color(190, 175, 170, 160));
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int steamNumber = 1; steamNumber <= 3; steamNumber++) {
            int steamX = cup.left() + cup.width() * steamNumber / 4;
            g2.draw(new CubicCurve2D.Double(
                    steamX, cup.top() - 8,
                    steamX - 14, cup.top() - 24,
                    steamX + 14, cup.top() - 38,
                    steamX, cup.top() - 56));
        }
    }

    private void drawCenteredText(Graphics2D g2, String text, int centerX, int baselineY) {
        FontMetrics metrics = g2.getFontMetrics();
        g2.drawString(text, centerX - metrics.stringWidth(text) / 2, baselineY);
    }

    /** Where the cup sits in the panel, and its tapered outline. */
    private record CupShape(int left, int top, int width, int height) {

        static CupShape fitInside(int panelWidth, int panelHeight) {
            int cupWidth = Math.max(MINIMUM_CUP_WIDTH, Math.min(MAXIMUM_CUP_WIDTH, panelWidth - 130));
            int cupHeight = cupWidth * 115 / 100;
            int cupLeft = (panelWidth - cupWidth) / 2;
            int cupTop = (panelHeight - cupHeight) / 2 + 10;
            return new CupShape(cupLeft, cupTop, cupWidth, cupHeight);
        }

        int centerX() {
            return left + width / 2;
        }

        int bottom() {
            return top + height;
        }

        Shape outline() {
            int taper = width / 7;
            Path2D.Double path = new Path2D.Double();
            path.moveTo(left, top);
            path.lineTo(left + width, top);
            path.lineTo(left + width - taper, bottom());
            path.lineTo(left + taper, bottom());
            path.closePath();
            return path;
        }
    }
}
