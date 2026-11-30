package cafe.gui;

import cafe.customer.Customer;
import cafe.game.CafeShift;
import cafe.game.GameListener;
import cafe.game.ServeResult;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;

/** VIEW: the strip along the top showing customers left, money earned and the latest message. */
public final class StatusBar extends JPanel implements GameListener {
    private final CafeShift shift;
    private final JLabel customersLeftLabel = createLabel();
    private final JLabel earnedLabel = createLabel();
    private final JLabel messageLabel = createLabel();

    public StatusBar(CafeShift shift) {
        this.shift = shift;
        setOpaque(false);
        setLayout(new FlowLayout(FlowLayout.CENTER, 36, 8));

        add(customersLeftLabel);
        add(earnedLabel);
        add(messageLabel);

        messageLabel.setText("Welcome!");
        refreshTotals();
    }

    private static JLabel createLabel() {
        JLabel label = new JLabel();
        label.setFont(CafeTheme.HEADING_FONT);
        label.setForeground(CafeTheme.COCOA_BROWN);
        return label;
    }

    @Override
    public void customerArrived(Customer customer) {
        messageLabel.setText("Make " + customer.getName() + "'s drink!");
        refreshTotals();
    }

    @Override
    public void drinkServed(ServeResult result) {
        messageLabel.setText(result.customer().getName() + " scored " + result.score() + " / 100");
        refreshTotals();
    }

    // The model has already updated its totals before it notifies us, so we simply read them (pull model).
    private void refreshTotals() {
        customersLeftLabel.setText("Customers left: " + shift.customersRemaining());
        earnedLabel.setText("Earned: " + MoneyFormatter.format(shift.totalEarnedCents()));
    }

    String messageText() {
        return messageLabel.getText();
    }

    String customersLeftText() {
        return customersLeftLabel.getText();
    }

    String earnedText() {
        return earnedLabel.getText();
    }
}
