package cafe.gui;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;

/** A white rounded card with padding, used to keep text readable on top of the polka dots. */
public final class CardPanel extends JPanel {

    public CardPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(36, 64, 36, 64));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            CafeTheme.enableSmoothDrawing(g2);
            CafeTheme.paintCard(g2, getWidth(), getHeight());
        } finally {
            g2.dispose();
        }
    }
}
