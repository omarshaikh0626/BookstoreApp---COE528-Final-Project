package bookstore;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/**
 * CustomerStartPanel.java
 * -----------------------------------------------------------------------
 * The customer-start-screen: the main shopping screen for a logged-in customer.
 *
 * THREE-PART LAYOUT:
 *   Top (NORTH):   Welcome message showing name, current points, and status
 *   Middle (CENTER): Table with Book Name, Book Price, and a Select checkbox
 *   Bottom (SOUTH): [Buy], [Redeem Points and Buy], [Logout] buttons
 *
 * BEHAVIORS:
 *   - Customer ticks checkboxes on desired books, then clicks Buy or Redeem
 *   - [Buy]:                 Calls Customer.buyBooks()     - no redemption
 *   - [Redeem Points and Buy]: Calls Customer.redeemAndBuy() - applies point discount
 *   - Both navigate to customer-cost-screen with the transaction results
 *   - [Logout]: Returns to the login screen
 *   - refresh(): Updates welcome message and resets the book table with all
 *                checkboxes unchecked (called each time this screen is shown)
 * -----------------------------------------------------------------------
 */
public class CustomerStartPanel extends JPanel {

    private BookStoreApp app;
    private BookStore    store;

    // The customer who is currently logged in
    private Customer currentCustomer;

    // Displays "Welcome <name>. You have P points. Your status is S."
    private JLabel welcomeLabel;

    // Table and model for displaying books with selection checkboxes
    private JTable            bookTable;
    private DefaultTableModel tableModel;

    // Displays feedback messages (e.g., "no books selected")
    private JLabel messageLabel;

    /**
     * Constructor - Receives the app for navigation and the store for book data.
     *
     * @param app   - The main BookStoreApp controller
     * @param store - The central BookStore data model
     */
    public CustomerStartPanel(BookStoreApp app, BookStore store) {
        this.app   = app;
        this.store = store;
        buildUI();
    }

    /**
     * setCustomer - Sets which customer is currently using this screen.
     * Must be called by BookStoreApp before navigating to this panel.
     *
     * @param customer - The authenticated Customer from the store
     */
    public void setCustomer(Customer customer) {
        this.currentCustomer = customer;
    }

    /**
     * buildUI - Constructs the three-part BorderLayout panel.
     */
    private void buildUI() {
        setLayout(new BorderLayout(10, 10));

        // ============================================================
        // TOP PART: Welcome message
        // ============================================================
        welcomeLabel = new JLabel("Welcome", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 13));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        add(welcomeLabel, BorderLayout.NORTH);

        // ============================================================
        // MIDDLE PART: Book table with checkboxes
        // Columns: Book Name | Book Price | Select (Boolean -> renders as checkbox)
        // ============================================================
        String[] columns = {"Book Name", "Book Price", "Select"};
        tableModel = new DefaultTableModel(columns, 0) {

            // Return Boolean.class for the Select column so Swing renders a checkbox
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 2) return Boolean.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                // Only the "Select" checkbox column can be toggled by the customer
                return column == 2;
            }
        };

        bookTable = new JTable(tableModel);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Set column widths for readability
        bookTable.getColumnModel().getColumn(0).setPreferredWidth(220);
        bookTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        bookTable.getColumnModel().getColumn(2).setPreferredWidth(60);

        JScrollPane scrollPane = new JScrollPane(bookTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Available Books"));
        add(scrollPane, BorderLayout.CENTER);

        // ============================================================
        // BOTTOM PART: Feedback label + three action buttons
        // ============================================================
        JPanel bottomPanel = new JPanel(new BorderLayout());

        // Error/info message displayed above the buttons
        messageLabel = new JLabel(" ", SwingConstants.CENTER);
        messageLabel.setForeground(Color.RED);
        bottomPanel.add(messageLabel, BorderLayout.NORTH);

        // Button row
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton buyButton    = new JButton("Buy");
        JButton redeemButton = new JButton("Redeem Points and Buy");
        JButton logoutButton = new JButton("Logout");
        buttonPanel.add(buyButton);
        buttonPanel.add(redeemButton);
        buttonPanel.add(logoutButton);
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);

        add(bottomPanel, BorderLayout.SOUTH);

        // ============================================================
        // Action Listeners
        // ============================================================

        // [Buy]: standard purchase - no point redemption
        buyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handlePurchase(false);
            }
        });

        // [Redeem Points and Buy]: apply point discount before charging
        redeemButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handlePurchase(true);
            }
        });

        // [Logout]: clear active customer and return to login screen
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                currentCustomer = null;
                app.showScreen(BookStoreApp.LOGIN);
            }
        });
    }

    /**
     * handlePurchase - Collects checked books, calculates cost, and processes the transaction.
     *
     * For regular buy  (redeem=false): calls Customer.buyBooks(totalCost)
     * For redeem & buy (redeem=true):  calls Customer.redeemAndBuy(totalCost)
     *
     * After the transaction, navigates to CustomerCostPanel with the results.
     * The Customer object directly updates its own points and state (State Pattern).
     *
     * @param redeem - true to redeem all available points, false for regular purchase
     */
    private void handlePurchase(boolean redeem) {
        // Collect all books where the Select checkbox is ticked
        ArrayList<Book> selectedBooks = new ArrayList<>();
        ArrayList<Book> allBooks      = store.getBooks();

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Boolean checked = (Boolean) tableModel.getValueAt(i, 2);
            if (checked != null && checked) {
                selectedBooks.add(allBooks.get(i));
            }
        }

        // Must select at least one book before proceeding
        if (selectedBooks.isEmpty()) {
            messageLabel.setText("Please select at least one book.");
            return;
        }

        // Calculate the raw total cost (sum of prices, no tax)
        double totalCost = 0;
        for (Book b : selectedBooks) {
            totalCost += b.getPrice();
        }

        // Process the transaction through the Customer (Context in State Pattern)
        double finalCost;
        if (redeem) {
            // Redeem all available points first, then calculate the reduced cost
            finalCost = currentCustomer.redeemAndBuy(totalCost);
        } else {
            // Regular purchase: pay full price, earn points
            finalCost = currentCustomer.buyBooks(totalCost);
        }

        // Navigate to the cost screen with the updated transaction data
        app.showCustomerCost(finalCost, currentCustomer.getPoints(), currentCustomer.getStatus());
    }

    /**
     * refresh - Updates the welcome message and reloads the book table.
     * All checkboxes are reset to unchecked on each visit.
     * Called by BookStoreApp.showScreen() every time this panel is shown.
     */
    public void refresh() {
        // Update the welcome message with the customer's current points and status
        if (currentCustomer != null) {
            welcomeLabel.setText(
                "Welcome " + currentCustomer.getUsername()
                + ".  You have " + currentCustomer.getPoints()
                + " points.  Your status is " + currentCustomer.getStatus() + "."
            );
        }

        // Reload all books with every checkbox starting as unchecked
        tableModel.setRowCount(0);
        for (Book b : store.getBooks()) {
            tableModel.addRow(new Object[]{b.getName(), b.getPrice(), Boolean.FALSE});
        }

        messageLabel.setText(" ");
    }
}
