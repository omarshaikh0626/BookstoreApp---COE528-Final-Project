package bookstore;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * CustomerCostPanel.java
 * -----------------------------------------------------------------------
 * The customer-cost-screen: displays the result of a completed purchase.
 *
 * THREE GUI ITEMS (top to bottom):
 *   1. "Total Cost: $TC"          - the final transaction cost after any redemption
 *   2. "Points: P, Status: S"     - the customer's updated points and status
 *   3. [Logout] button            - returns to the login screen
 *
 * Data is populated via setData() called from BookStoreApp.showCustomerCost()
 * before this panel is shown.
 * -----------------------------------------------------------------------
 */
public class CustomerCostPanel extends JPanel {

    private BookStoreApp app;

    // Labels updated after each transaction
    private JLabel totalCostLabel;
    private JLabel pointsStatusLabel;

    /**
     * Constructor - Takes a reference to the main app for navigation.
     *
     * @param app - The main BookStoreApp controller
     */
    public CustomerCostPanel(BookStoreApp app) {
        this.app = app;
        buildUI();
    }

    /**
     * buildUI - Creates the three GUI items stacked vertically.
     */
    private void buildUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.anchor = GridBagConstraints.CENTER;

        // ---- Top item: Total Cost ----
        totalCostLabel = new JLabel("Total Cost: $0.00");
        totalCostLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(totalCostLabel, gbc);

        // ---- Middle item: Points and Status ----
        pointsStatusLabel = new JLabel("Points: 0, Status: Silver");
        pointsStatusLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridy = 1;
        add(pointsStatusLabel, gbc);

        // ---- Bottom item: Logout button ----
        JButton logoutButton = new JButton("Logout");
        gbc.gridy = 2;
        add(logoutButton, gbc);

        // Return to the login screen when Logout is clicked
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                app.showScreen(BookStoreApp.LOGIN);
            }
        });
    }

    /**
     * setData - Populates the cost and points/status labels with transaction results.
     * Called by BookStoreApp.showCustomerCost() immediately before this panel is shown.
     *
     * @param totalCost - Final transaction cost (after any point redemption), in CAD
     * @param points    - Customer's updated point total after the transaction
     * @param status    - Customer's updated status ("Gold" or "Silver")
     */
    public void setData(double totalCost, int points, String status) {
        // Format the cost to 2 decimal places for a clean dollar display
        totalCostLabel.setText(String.format("Total Cost: $%.2f", totalCost));
        pointsStatusLabel.setText("Points: " + points + ",  Status: " + status);
    }
}
