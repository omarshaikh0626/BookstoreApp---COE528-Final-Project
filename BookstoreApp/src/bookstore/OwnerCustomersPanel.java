package bookstore;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/**
 * OwnerCustomersPanel.java
 * -----------------------------------------------------------------------
 * The owner-customers-screen: lets the Owner manage registered customers.
 *
 * THREE-PART LAYOUT:
 *   Top (CENTER):    Table with columns "Username", "Password", "Points"
 *   Middle (SOUTH top):  Username field, Password field, [Add] button
 *   Bottom (SOUTH bottom): [Delete] button, [Back] button
 *
 * BEHAVIORS:
 *   - [Add]:    Validates inputs and registers a new customer (0 points)
 *   - [Delete]: Removes the selected customer from the store
 *   - [Back]:   Returns to the owner-start-screen
 *   - refresh(): Reloads the table from current store data (called on each visit)
 * -----------------------------------------------------------------------
 */
public class OwnerCustomersPanel extends JPanel {

    private BookStoreApp app;
    private BookStore    store;

    // Table and its model for displaying registered customers
    private JTable            customerTable;
    private DefaultTableModel tableModel;

    // Input fields for registering a new customer
    private JTextField usernameField;
    private JTextField passwordField;

    // Displays validation error messages to the owner
    private JLabel messageLabel;

    /**
     * Constructor - Receives the app for navigation and the store for data access.
     *
     * @param app   - The main BookStoreApp controller
     * @param store - The central BookStore data model
     */
    public OwnerCustomersPanel(BookStoreApp app, BookStore store) {
        this.app   = app;
        this.store = store;
        buildUI();
    }

    /**
     * buildUI - Constructs the three-part BorderLayout panel.
     */
    private void buildUI() {
        setLayout(new BorderLayout(10, 10));

        // ============================================================
        // TOP PART: Customer table (Username, Password, Points)
        // ============================================================
        String[] columns = {"Username", "Password", "Points"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Prevent direct cell editing
            }
        };

        customerTable = new JTable(tableModel);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(customerTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Customers"));
        add(scrollPane, BorderLayout.CENTER);

        // ============================================================
        // MIDDLE PART: Add Customer form (Username, Password, [Add])
        // ============================================================
        JPanel middlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        middlePanel.setBorder(BorderFactory.createTitledBorder("Add Customer"));

        middlePanel.add(new JLabel("Username:"));
        usernameField = new JTextField(12);
        middlePanel.add(usernameField);

        middlePanel.add(new JLabel("Password:"));
        passwordField = new JTextField(12);
        middlePanel.add(passwordField);

        JButton addButton = new JButton("Add");
        middlePanel.add(addButton);

        // Feedback label for validation errors
        messageLabel = new JLabel(" ");
        messageLabel.setForeground(Color.RED);
        middlePanel.add(messageLabel);

        // ============================================================
        // BOTTOM PART: [Delete] and [Back] buttons
        // ============================================================
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        JButton deleteButton = new JButton("Delete");
        JButton backButton   = new JButton("Back");
        bottomPanel.add(deleteButton);
        bottomPanel.add(backButton);

        // Stack middle and bottom into the SOUTH region
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(middlePanel, BorderLayout.NORTH);
        southPanel.add(bottomPanel, BorderLayout.SOUTH);
        add(southPanel, BorderLayout.SOUTH);

        // ============================================================
        // Action Listeners
        // ============================================================

        // [Add]: validate inputs and register a new customer in the store
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAdd();
            }
        });

        // [Delete]: remove the selected customer from the store
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDelete();
            }
        });

        // [Back]: return to the owner home screen
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                messageLabel.setText(" ");
                app.showScreen(BookStoreApp.OWNER_START);
            }
        });
    }

    /**
     * handleAdd - Validates inputs and registers a new customer with 0 points.
     * Rejects empty fields, the reserved "admin" username, and duplicate usernames.
     */
    private void handleAdd() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        // Validate: username must not be empty
        if (username.isEmpty()) {
            messageLabel.setText("Username cannot be empty.");
            return;
        }

        // Validate: password must not be empty
        if (password.isEmpty()) {
            messageLabel.setText("Password cannot be empty.");
            return;
        }

        // Validate: "admin" is reserved for the owner
        if (username.equalsIgnoreCase("admin")) {
            messageLabel.setText("'admin' is a reserved username.");
            return;
        }

        // Validate: no duplicate usernames allowed
        for (Customer c : store.getCustomers()) {
            if (c.getUsername().equalsIgnoreCase(username)) {
                messageLabel.setText("Username already exists.");
                return;
            }
        }

        // All checks passed: add customer to store (starts with 0 points, Silver)
        store.addCustomer(username, password);
        usernameField.setText("");
        passwordField.setText("");
        messageLabel.setText(" ");
        refresh();
    }

    /**
     * handleDelete - Removes the customer at the selected table row from the store.
     * Shows an error if no row is currently selected.
     */
    private void handleDelete() {
        int selectedRow = customerTable.getSelectedRow();

        if (selectedRow == -1) {
            messageLabel.setText("Please select a customer to delete.");
            return;
        }

        // Table rows and ArrayList indices are kept in sync by refresh()
        ArrayList<Customer> customers  = store.getCustomers();
        Customer customerToDelete      = customers.get(selectedRow);
        store.deleteCustomer(customerToDelete);

        messageLabel.setText(" ");
        refresh(); // Reload table to reflect the deletion
    }

    /**
     * refresh - Clears the table and repopulates it from current store data.
     * Called every time this panel is navigated to (via BookStoreApp.showScreen()).
     */
    public void refresh() {
        tableModel.setRowCount(0); // Remove all existing rows

        // Re-add every customer from the store in order
        for (Customer c : store.getCustomers()) {
            tableModel.addRow(new Object[]{c.getUsername(), c.getPassword(), c.getPoints()});
        }
    }
}
