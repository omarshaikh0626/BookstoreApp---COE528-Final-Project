package bookstore;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * BookStoreApp.java
 * -----------------------------------------------------------------------
 * Main entry point and primary controller for the Bookstore Application.
 *
 * RESPONSIBILITIES:
 *   - Creates and manages the single JFrame window (one-window rule enforced)
 *   - Uses CardLayout to swap panels inside the same window (no new windows opened)
 *   - Handles the [x] close button: saves all data before exiting
 *   - Provides showScreen() for all panels to navigate between screens
 *   - Provides login() to authenticate users (Owner or Customer)
 *
 * SCREENS MANAGED (via CardLayout):
 *   LOGIN, OWNER_START, OWNER_BOOKS, OWNER_CUSTOMERS,
 *   CUSTOMER_START, CUSTOMER_COST
 * -----------------------------------------------------------------------
 */
public class BookStoreApp {

    // The single application window - only one is ever opened
    private JFrame frame;

    // CardLayout swaps panels in-place within the same window
    private CardLayout cardLayout;
    private JPanel mainPanel;

    // The central data model shared by all panels
    private BookStore store;

    // ---- Screen name constants used with CardLayout ----
    public static final String LOGIN             = "LOGIN";
    public static final String OWNER_START       = "OWNER_START";
    public static final String OWNER_BOOKS       = "OWNER_BOOKS";
    public static final String OWNER_CUSTOMERS   = "OWNER_CUSTOMERS";
    public static final String CUSTOMER_START    = "CUSTOMER_START";
    public static final String CUSTOMER_COST     = "CUSTOMER_COST";

    // ---- Panel instances - created once, reused throughout the session ----
    private LoginPanel           loginPanel;
    private OwnerStartPanel      ownerStartPanel;
    private OwnerBooksPanel      ownerBooksPanel;
    private OwnerCustomersPanel  ownerCustomersPanel;
    private CustomerStartPanel   customerStartPanel;
    private CustomerCostPanel    customerCostPanel;

    /**
     * Constructor - Initializes the data store, builds the window, and shows the login screen.
     */
    public BookStoreApp() {
        // Load persisted data from books.txt and customers.txt
        store = new BookStore();
        store.loadData();

        // ---- Set up the single application window ----
        frame = new JFrame("Bookstore App");
        frame.setSize(620, 480);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setLocationRelativeTo(null); // Center the window on screen

        // Handle [x] button: save all data to files before exiting
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                // Persist books and customers to their text files
                store.saveData();
                System.exit(0);
            }
        });

        // ---- Set up CardLayout container ----
        cardLayout = new CardLayout();
        mainPanel  = new JPanel(cardLayout);

        // Create all screen panels (each receives references they need)
        loginPanel          = new LoginPanel(this);
        ownerStartPanel     = new OwnerStartPanel(this);
        ownerBooksPanel     = new OwnerBooksPanel(this, store);
        ownerCustomersPanel = new OwnerCustomersPanel(this, store);
        customerStartPanel  = new CustomerStartPanel(this, store);
        customerCostPanel   = new CustomerCostPanel(this);

        // Register each panel with its screen name constant
        mainPanel.add(loginPanel,          LOGIN);
        mainPanel.add(ownerStartPanel,     OWNER_START);
        mainPanel.add(ownerBooksPanel,     OWNER_BOOKS);
        mainPanel.add(ownerCustomersPanel, OWNER_CUSTOMERS);
        mainPanel.add(customerStartPanel,  CUSTOMER_START);
        mainPanel.add(customerCostPanel,   CUSTOMER_COST);

        frame.add(mainPanel);
        frame.setVisible(true);
        // App starts on the login screen (CardLayout shows first-added panel by default)
    }

    /**
     * getStore - Returns the central BookStore data model.
     * Used by panels that need direct access to book or customer data.
     *
     * @return The shared BookStore instance
     */
    public BookStore getStore() {
        return store;
    }

    /**
     * showScreen - Switches the visible panel to the named screen.
     * Refreshes data-driven panels before displaying them so they always show current data.
     *
     * @param name - One of the screen name constants (LOGIN, OWNER_BOOKS, etc.)
     */
    public void showScreen(String name) {
        // Refresh panels that display live store data before showing them
        if (name.equals(OWNER_BOOKS)) {
            ownerBooksPanel.refresh();
        } else if (name.equals(OWNER_CUSTOMERS)) {
            ownerCustomersPanel.refresh();
        } else if (name.equals(CUSTOMER_START)) {
            customerStartPanel.refresh();
        }
        cardLayout.show(mainPanel, name);
    }

    /**
     * setCurrentCustomer - Sets which customer is currently logged in.
     * Must be called BEFORE calling showScreen(CUSTOMER_START).
     *
     * @param customer - The authenticated Customer object from the store
     */
    public void setCurrentCustomer(Customer customer) {
        customerStartPanel.setCustomer(customer);
    }

    /**
     * showCustomerCost - Navigates to the cost screen after a purchase.
     * Passes the transaction result data to CustomerCostPanel before showing it.
     *
     * @param totalCost - Final transaction cost (after any point redemption)
     * @param points    - Customer's updated point total after the transaction
     * @param status    - Customer's updated status ("Gold" or "Silver")
     */
    public void showCustomerCost(double totalCost, int points, String status) {
        customerCostPanel.setData(totalCost, points, status);
        cardLayout.show(mainPanel, CUSTOMER_COST);
    }

    /**
     * login - Validates the entered credentials and returns the appropriate user object.
     * Returns an Owner if admin credentials are entered.
     * Returns a Customer if a registered customer's credentials match.
     * Returns null if credentials are invalid.
     *
     * @param username - Username entered at the login screen
     * @param password - Password entered at the login screen
     * @return Owner, Customer, or null
     */
    public Object login(String username, String password) {
        // Check for the fixed owner credentials
        if (username.equals("admin") && password.equals("admin")) {
            return new Owner();
        }
        // Check registered customers in the store
        return store.findCustomer(username, password);
    }

    /**
     * main - Application entry point.
     * Launches the app on the Swing Event Dispatch Thread for thread safety.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new BookStoreApp();
            }
        });
    }
}
