package cafe.gui;

import cafe.game.ShiftSummary;

import javax.swing.JLabel;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** The end-of-shift screen: totals, a star rating and a button to play again. */
public final class SummaryScreen extends PolkaDotPanel {
    private static final int THREE_STAR_AVERAGE = 85;
    private static final int TWO_STAR_AVERAGE = 60;

    private final JLabel customersLabel = createLabel(CafeTheme.HEADING_FONT);
    private final JLabel averageLabel = createLabel(CafeTheme.HEADING_FONT);
    private final JLabel earnedLabel = createLabel(CafeTheme.HEADING_FONT);
    private final JLabel ratingLabel = createLabel(CafeTheme.HEADING_FONT);
    private final CuteButton playAgainButton = new CuteButton("Play again");

    public SummaryScreen(Runnable onPlayAgain) {
        setLayout(new GridBagLayout());
        CardPanel card = new CardPanel(new GridBagLayout());
        add(card);

        GridBagConstraints position = new GridBagConstraints();
        position.gridx = 0;
        position.insets = new Insets(6, 0, 6, 0);

        JLabel title = createLabel(CafeTheme.TITLE_FONT);
        title.setText("Shift complete!");

        position.gridy = 0;
        card.add(title, position);
        position.gridy = 1;
        card.add(customersLabel, position);
        position.gridy = 2;
        card.add(averageLabel, position);
        position.gridy = 3;
        card.add(earnedLabel, position);
        position.gridy = 4;
        card.add(ratingLabel, position);

        playAgainButton.addActionListener(event -> onPlayAgain.run());
        position.gridy = 5;
        position.insets = new Insets(24, 0, 0, 0);
        card.add(playAgainButton, position);
    }

    private static JLabel createLabel(Font font) {
        JLabel label = new JLabel();
        label.setFont(font);
        label.setForeground(CafeTheme.COCOA_BROWN);
        return label;
    }

    public void showSummary(ShiftSummary summary) {
        customersLabel.setText("Customers served: " + summary.customersServed());
        averageLabel.setText("Average score: " + summary.averageScore() + " / 100");
        earnedLabel.setText("Total earned: " + MoneyFormatter.format(summary.totalEarnedCents()));
        ratingLabel.setText("Rating: " + starsFor(summary.averageScore()) + " out of 3 stars");
    }

    static int starsFor(int averageScore) {
        if (averageScore >= THREE_STAR_AVERAGE) {
            return 3;
        }
        if (averageScore >= TWO_STAR_AVERAGE) {
            return 2;
        }
        return 1;
    }

    /** Pretends the player clicked "Play again" (used by tests). */
    void clickPlayAgainButton() {
        playAgainButton.doClick();
    }

    String summaryText() {
        return String.join("\n",
                customersLabel.getText(), averageLabel.getText(), earnedLabel.getText(), ratingLabel.getText());
    }
}
