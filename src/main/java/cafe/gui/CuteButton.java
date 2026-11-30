package cafe.gui;

import javax.swing.JButton;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.Color;

/** A rounded pastel button that brightens on hover and can be "highlighted" to show a selection. */
public final class CuteButton extends JButton {
    private static final int CORNER_DIAMETER = 28;
    private static final int SHADOW_OFFSET = 3;

    private boolean highlighted;
    private boolean mouseIsOver;

    public CuteButton(String text) {
        super(text);
        setFont(CafeTheme.BUTTON_FONT);
        setForeground(CafeTheme.COCOA_BROWN);
        setMargin(new Insets(8, 16, 8, 16));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                mouseIsOver = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent event) {
                mouseIsOver = false;
                repaint();
            }
        });
    }

    public boolean isHighlighted() {
        return highlighted;
    }

    /** Highlighted buttons show which option is currently selected. */
    public void setHighlighted(boolean highlighted) {
        this.highlighted = highlighted;
        repaint();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setForeground(enabled ? CafeTheme.COCOA_BROWN : CafeTheme.DISABLED_TEXT);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            CafeTheme.enableSmoothDrawing(g2);
            int buttonWidth = getWidth();
            int buttonHeight = getHeight() - SHADOW_OFFSET;

            g2.setColor(new Color(107, 66, 52, 40));
            g2.fillRoundRect(0, SHADOW_OFFSET, buttonWidth, buttonHeight, CORNER_DIAMETER, CORNER_DIAMETER);
            g2.setColor(fillColor());
            g2.fillRoundRect(0, 0, buttonWidth, buttonHeight, CORNER_DIAMETER, CORNER_DIAMETER);
        } finally {
            g2.dispose();
        }
        super.paintComponent(graphics);   // draws the text on top
    }

    private Color fillColor() {
        if (!isEnabled()) {
            return CafeTheme.DISABLED_FILL;
        }
        if (highlighted) {
            return CafeTheme.MINT_DARK;
        }
        if (mouseIsOver) {
            return CafeTheme.PINK_HOVER;
        }
        return CafeTheme.PINK;
    }
}
