package cafe.gui;

import cafe.customer.Customer;
import cafe.drinks.Order;
import cafe.game.GameListener;
import cafe.game.ServeResult;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Locale;

/**
 * VIEW: draws the customer and a speech bubble with their order. After the drink is served
 * the customer shows a happy, okay or upset face with the score. All drawing is plain Java2D,
 * so no image files are needed (replace with sprites later if you like).
 */
public final class CustomerPanel extends JPanel implements GameListener {

    enum Reaction { WAITING, HAPPY, OKAY, UPSET }

    private static final int HAPPY_SCORE_MINIMUM = 80;
    private static final int OKAY_SCORE_MINIMUM = 50;
    private static final Color SKIN_COLOR = new Color(0xFFDDBF);
    private static final Color EYE_COLOR = new Color(0x4A3028);
    private static final Color[] HAIR_COLORS = {
            new Color(0x5B3A29), new Color(0xE8B64C), new Color(0xC65D5D),
            new Color(0x3F3F55), new Color(0x8A5FBF)
    };
    private static final Color[] SHIRT_COLORS = {
            new Color(0xA8D8EA), new Color(0xFFD3B6), new Color(0xD5C6E0),
            new Color(0xB5EAD7), new Color(0xFFC8DD)
    };
    private static final int BUBBLE_MARGIN = 16;
    private static final int BUBBLE_HEIGHT = 200;
    private static final int LINE_SPACING = 22;
    private static final int HEAD_RADIUS = 58;

    private Customer customer;
    private Reaction reaction = Reaction.WAITING;
    private List<String> feedbackLines = List.of();
    private int customersSeen;

    public CustomerPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(340, 440));
    }

    // ---------------------------------------------------------------- observer events

    @Override
    public void customerArrived(Customer arrivingCustomer) {
        customer = arrivingCustomer;
        reaction = Reaction.WAITING;
        feedbackLines = List.of();
        customersSeen++;
        repaint();
    }

    @Override
    public void drinkServed(ServeResult result) {
        reaction = reactionForScore(result.score());
        feedbackLines = List.of(
                headlineFor(reaction),
                "Score: " + result.score() + " / 100",
                "You earned " + MoneyFormatter.format(result.earnedCents())
        );
        repaint();
    }

    // ---------------------------------------------------------------- text helpers (tested without drawing)

    static Reaction reactionForScore(int score) {
        if (score >= HAPPY_SCORE_MINIMUM) {
            return Reaction.HAPPY;
        }
        if (score >= OKAY_SCORE_MINIMUM) {
            return Reaction.OKAY;
        }
        return Reaction.UPSET;
    }

    static String headlineFor(Reaction reaction) {
        return switch (reaction) {
            case HAPPY -> "Yum! Thank you!";
            case OKAY -> "Thanks, it's okay.";
            case UPSET -> "Hmm, not what I ordered.";
            case WAITING -> "";
        };
    }

    /** The lines of the speech bubble that describe an order, with ingredients in alphabetical order. */
    static List<String> describeOrder(Order order) {
        List<String> lines = new ArrayList<>();
        String temperatureWord = order.temperature().displayName().toLowerCase(Locale.ROOT);
        lines.add("One " + temperatureWord + " " + order.drinkType() + ", please:");

        for (Map.Entry<String, Integer> ingredient : new TreeMap<>(order.ingredients()).entrySet()) {
            lines.add("  " + ingredient.getValue() + " x " + ingredient.getKey());
        }
        return lines;
    }

    private List<String> bubbleLines() {
        if (customer == null) {
            return List.of("Welcome to the cafe!", "Your first customer is on the way.");
        }
        if (reaction != Reaction.WAITING) {
            return feedbackLines;
        }

        List<String> lines = new ArrayList<>();
        lines.add("Hi, I'm " + customer.getName() + "!");
        lines.addAll(describeOrder(customer.getOrder()));
        return lines;
    }

    // ---------------------------------------------------------------- drawing

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            CafeTheme.enableSmoothDrawing(g2);
            CafeTheme.paintCardFill(g2, getWidth(), getHeight());

            g2.setClip(CafeTheme.cardShape(getWidth(), getHeight()));   // keep the shirt inside the card
            drawPerson(g2, getWidth() / 2, getHeight() - 120);
            g2.setClip(null);

            drawSpeechBubble(g2);
            CafeTheme.paintCardBorder(g2, getWidth(), getHeight());
        } finally {
            g2.dispose();
        }
    }

    private void drawSpeechBubble(Graphics2D g2) {
        int bubbleWidth = getWidth() - 2 * BUBBLE_MARGIN - 8;
        int bubbleLeft = BUBBLE_MARGIN + 4;
        int bubbleTop = BUBBLE_MARGIN + 4;
        int centerX = getWidth() / 2;
        int bubbleBottom = bubbleTop + BUBBLE_HEIGHT;

        Polygon tail = new Polygon(
                new int[]{centerX - 16, centerX + 16, centerX},
                new int[]{bubbleBottom, bubbleBottom, bubbleBottom + 22},
                3);

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(bubbleLeft, bubbleTop, bubbleWidth, BUBBLE_HEIGHT, 30, 30);
        g2.fillPolygon(tail);
        g2.setColor(CafeTheme.COCOA_BROWN);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawRoundRect(bubbleLeft, bubbleTop, bubbleWidth, BUBBLE_HEIGHT, 30, 30);
        g2.drawLine(centerX - 16, bubbleBottom, centerX, bubbleBottom + 22);
        g2.drawLine(centerX + 16, bubbleBottom, centerX, bubbleBottom + 22);
        g2.setColor(Color.WHITE);
        g2.drawLine(centerX - 14, bubbleBottom, centerX + 14, bubbleBottom);   // hides the bubble outline under the tail

        int baselineY = bubbleTop + 36;
        boolean isFirstLine = true;
        for (String line : bubbleLines()) {
            g2.setColor(CafeTheme.COCOA_BROWN);
            g2.setFont(isFirstLine ? CafeTheme.HEADING_FONT : CafeTheme.BODY_FONT);
            drawLeftAlignedText(g2, line, bubbleLeft + 20, baselineY);
            baselineY += LINE_SPACING;
            isFirstLine = false;
        }
    }

    private void drawLeftAlignedText(Graphics2D g2, String text, int leftX, int baselineY) {
        FontMetrics metrics = g2.getFontMetrics();
        g2.drawString(text, leftX, baselineY + metrics.getAscent() / 4);
    }

    private void drawPerson(Graphics2D g2, int centerX, int headCenterY) {
        int styleIndex = Math.max(customersSeen - 1, 0) % HAIR_COLORS.length;

        g2.setColor(SHIRT_COLORS[styleIndex]);
        g2.fillRoundRect(centerX - 78, headCenterY + HEAD_RADIUS - 6, 156, 100, 60, 60);

        g2.setColor(HAIR_COLORS[styleIndex]);
        g2.fillOval(centerX - HEAD_RADIUS - 6, headCenterY - HEAD_RADIUS - 10, 2 * HEAD_RADIUS + 12, 2 * HEAD_RADIUS + 6);

        g2.setColor(SKIN_COLOR);
        g2.fillOval(centerX - HEAD_RADIUS, headCenterY - HEAD_RADIUS + 6, 2 * HEAD_RADIUS, 2 * HEAD_RADIUS - 4);

        g2.setColor(HAIR_COLORS[styleIndex]);
        g2.fillArc(centerX - HEAD_RADIUS, headCenterY - HEAD_RADIUS + 2, 2 * HEAD_RADIUS, HEAD_RADIUS, 0, 180);

        g2.setColor(new Color(255, 150, 170, 130));
        g2.fillOval(centerX - 50, headCenterY + 12, 22, 14);
        g2.fillOval(centerX + 28, headCenterY + 12, 22, 14);

        drawEyes(g2, centerX, headCenterY);
        drawMouth(g2, centerX, headCenterY);
    }

    private void drawEyes(Graphics2D g2, int centerX, int headCenterY) {
        g2.setColor(EYE_COLOR);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        if (reaction == Reaction.HAPPY) {
            g2.drawArc(centerX - 34, headCenterY - 4, 20, 14, 30, 120);
            g2.drawArc(centerX + 14, headCenterY - 4, 20, 14, 30, 120);
            return;
        }

        g2.fillOval(centerX - 30, headCenterY - 6, 13, 17);
        g2.fillOval(centerX + 17, headCenterY - 6, 13, 17);

        if (reaction == Reaction.UPSET) {
            g2.drawLine(centerX - 36, headCenterY - 16, centerX - 14, headCenterY - 10);
            g2.drawLine(centerX + 36, headCenterY - 16, centerX + 14, headCenterY - 10);
        }
    }

    private void drawMouth(Graphics2D g2, int centerX, int headCenterY) {
        g2.setColor(EYE_COLOR);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (reaction) {
            case HAPPY -> g2.drawArc(centerX - 18, headCenterY + 14, 36, 24, 200, 140);
            case WAITING -> g2.drawArc(centerX - 12, headCenterY + 18, 24, 14, 200, 140);
            case OKAY -> g2.drawLine(centerX - 11, headCenterY + 28, centerX + 11, headCenterY + 28);
            case UPSET -> g2.drawArc(centerX - 16, headCenterY + 24, 32, 22, 20, 140);
        }
    }
}
