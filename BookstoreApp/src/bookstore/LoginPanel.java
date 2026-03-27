package bookstore;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * LoginPanel.java
 * -----------------------------------------------------------------------
 * The initial login screen shown when the application starts.
 *
 * GUI ITEMS:
 *   - Username text field
 *   - Password field (input masked)
 *   - [Login] button
 *   - Error message label (shown on invalid login)
 *
 * BEHAVIOR:
 *   - Owner (admin/admin) -> navigates to owner-start-screen
 *   - Registered customer -> navigates to customer-start-screen
 *   - Invalid credentials -> shows a red error message
 * -----------------------------------------------------------------------
 */
public class LoginPanel extends JPanel {

    private BookStoreApp app;

    // Input components
    private JTextField    usernameField;
    private JPasswordField passwordField;

    // Displays an error message when login fails
    private JLabel messageLabel;

    /**
     * Constructor - Takes a reference to the main app for navigation and authentication.
     *
     * @param app - The main BookStoreApp controller
     */
    public LoginPanel(BookStoreApp app) {
        this.app = app;
        buildUI();
    }

    /**
     * buildUI - Constructs and arranges all GUI components using GridBagLayout.
     */
    private void buildUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

        // ---- Title label ----
        JLabel titleLabel = new JLabel("Welcome to the BookStore App");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(titleLabel, gbc);

        // ---- Username row ----
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(new JLabel("Username:"), gbc);

        usernameField = new JTextField(15);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        add(usernameField, gbc);

        // ---- Password row ----
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        add(new JLabel("Password:"), gbc);

        passwordField = new JPasswordField(15); // Masks typed characters
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        add(passwordField, gbc);

        // ---- Login button ----
        JButton loginButton = new JButton("Login");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(loginButton, gbc);

        // ---- Error / feedback message label ----
        messageLabel = new JLabel(" ");
        messageLabel.setForeground(Color.RED);
        gbc.gridy = 4;
        add(messageLabel, gbc);

        // Clicking [Login] triggers credential validation
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        // Pressing Enter in the password field also triggers login (convenience)
        passwordField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
    }

    /**
     * handleLogin - Reads entered credentials and uses BookStoreApp.login() to authenticate.
     * Routes to owner-start-screen or customer-start-screen on success.
     * Shows an error message on failure.
     */
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        // Delegate authentication to BookStoreApp.login()
        Object user = app.login(username, password);

        if (user instanceof Owner) {
            // Successful owner login: go to the owner home screen
            clearFields();
            app.showScreen(BookStoreApp.OWNER_START);

        } else if (user instanceof Customer) {
            // Successful customer login: set active customer, go to shopping screen
            clearFields();
            app.setCurrentCustomer((Customer) user);
            app.showScreen(BookStoreApp.CUSTOMER_START);

        } else {
            // Invalid credentials
            messageLabel.setText("Invalid username or password.");
        }
    }

    /**
     * clearFields - Resets input fields and removes any error message.
     * Called after a successful login so fields are blank on next visit.
     */
    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        messageLabel.setText(" ");
    }
}
