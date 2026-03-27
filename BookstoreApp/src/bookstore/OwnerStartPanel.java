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
 * OwnerStartPanel.java
 * -----------------------------------------------------------------------
 * The home screen displayed to the Owner after a successful login.
 * This is the owner-start-screen described in the project spec.
 *
 * GUI ITEMS:
 *   - [Books]     button -> navigates to owner-books-screen
 *   - [Customers] button -> navigates to owner-customers-screen
 *   - [Logout]    button -> returns to the login screen
 * -----------------------------------------------------------------------
 */
public class OwnerStartPanel extends JPanel {

    private BookStoreApp app;

    /**
     * Constructor - Takes a reference to the main app for navigation.
     *
     * @param app - The main BookStoreApp controller
     */
    public OwnerStartPanel(BookStoreApp app) {
        this.app = app;
        buildUI();
    }

    /**
     * buildUI - Creates and lays out the three navigation buttons.
     */
    private void buildUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ---- Title ----
        JLabel titleLabel = new JLabel("Owner Dashboard", javax.swing.SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(titleLabel, gbc);

        // ---- [Books] button: go to book inventory management screen ----
        JButton booksButton = new JButton("Books");
        gbc.gridy = 1;
        add(booksButton, gbc);

        // ---- [Customers] button: go to customer management screen ----
        JButton customersButton = new JButton("Customers");
        gbc.gridy = 2;
        add(customersButton, gbc);

        // ---- [Logout] button: return to login screen ----
        JButton logoutButton = new JButton("Logout");
        gbc.gridy = 3;
        add(logoutButton, gbc);

        // Navigate to the owner-books-screen
        booksButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                app.showScreen(BookStoreApp.OWNER_BOOKS);
            }
        });

        // Navigate to the owner-customers-screen
        customersButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                app.showScreen(BookStoreApp.OWNER_CUSTOMERS);
            }
        });

        // Return to the login screen
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                app.showScreen(BookStoreApp.LOGIN);
            }
        });
    }
}
