package cafe.gui;

import javax.swing.SwingUtilities;

/** Starts the graphical game. Run this class's main method to play. */
public final class CafeApp {
    private CafeApp() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CafeWindow().setVisible(true));
    }
}
