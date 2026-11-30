package cafe.gui;

import cafe.scoring.Difficulty;

import javax.swing.JLabel;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/** The title screen where the player picks a difficulty, which starts a shift. */
public final class StartScreen extends PolkaDotPanel {
    private final Map<Difficulty, CuteButton> difficultyButtons = new EnumMap<>(Difficulty.class);

    public StartScreen(Consumer<Difficulty> onDifficultyChosen) {
        setLayout(new GridBagLayout());
        CardPanel card = new CardPanel(new GridBagLayout());
        add(card);

        GridBagConstraints position = new GridBagConstraints();
        position.gridx = 0;
        position.insets = new Insets(6, 0, 6, 0);

        position.gridy = 0;
        card.add(createLabel("Make My Own Cafe", CafeTheme.TITLE_FONT), position);
        position.gridy = 1;
        position.insets = new Insets(0, 0, 28, 0);
        card.add(createLabel("Take orders, make drinks, earn tips!", CafeTheme.HEADING_FONT), position);

        int rowNumber = 2;
        for (Difficulty difficulty : Difficulty.values()) {
            CuteButton button = new CuteButton("Play on " + difficulty.displayName());
            button.addActionListener(event -> onDifficultyChosen.accept(difficulty));
            difficultyButtons.put(difficulty, button);

            position.gridy = rowNumber++;
            position.insets = new Insets(8, 0, 0, 0);
            card.add(button, position);

            position.gridy = rowNumber++;
            position.insets = new Insets(2, 0, 10, 0);
            card.add(createLabel(difficulty.description(), CafeTheme.SMALL_FONT), position);
        }
    }

    private static JLabel createLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(CafeTheme.COCOA_BROWN);
        return label;
    }

    /** Pretends the player clicked the button for this difficulty (used by tests). */
    void clickDifficultyButton(Difficulty difficulty) {
        difficultyButtons.get(difficulty).doClick();
    }
}
