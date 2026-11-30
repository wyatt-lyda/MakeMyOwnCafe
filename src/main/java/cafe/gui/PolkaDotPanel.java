package cafe.gui;

import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** A cream-colored panel with pink polka dots; every screen of the game sits on one. */
public class PolkaDotPanel extends JPanel {
    private static final int DOT_SPACING = 56;
    private static final int DOT_DIAMETER = 26;

    public PolkaDotPanel() {
        setBackground(CafeTheme.CREAM);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);   // fills the cream background
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            CafeTheme.enableSmoothDrawing(g2);
            g2.setColor(CafeTheme.POLKA_DOT_PINK);

            int rowNumber = 0;
            for (int y = 0; y < getHeight() + DOT_SPACING; y += DOT_SPACING) {
                int rowShift = (rowNumber % 2 == 0) ? 0 : DOT_SPACING / 2;
                for (int x = -DOT_SPACING; x < getWidth() + DOT_SPACING; x += DOT_SPACING) {
                    g2.fillOval(x + rowShift, y, DOT_DIAMETER, DOT_DIAMETER);
                }
                rowNumber++;
            }
        } finally {
            g2.dispose();
        }
    }
}
