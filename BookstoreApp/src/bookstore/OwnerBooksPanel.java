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
 * OwnerBooksPanel.java
 * -----------------------------------------------------------------------
 * The owner-books-screen: lets the Owner manage the book inventory.
 *
 * THREE-PART LAYOUT:
 *   Top (CENTER):   Table with columns "Book Name" and "Book Price"
 *   Middle (SOUTH top): Name field, Price field, [Add] button
 *   Bottom (SOUTH bottom): [Delete] button, [Back] button
 *
 * BEHAVIORS:
 *   - [Add]:    Validates inputs and adds a new book (no duplicates allowed)
 *   - [Delete]: Removes the selected row/book from the store
 *   - [Back]:   Returns to the owner-start-screen
 *   - refresh(): Reloads the table from current store data (called on each visit)
 * -----------------------------------------------------------------------
 */
public class OwnerBooksPanel extends JPanel {

    private BookStoreApp app;
    private BookStore    store;

    // Table and its model for displaying the book inventory
    private JTable            bookTable;
    private DefaultTableModel tableModel;

    // Input fields for adding a new book
    private JTextField nameField;
    private JTextField priceField;

    // Displays validation error messages to the owner
    private JLabel messageLabel;

    /**
     * Constructor - Receives the app for navigation and the store for data access.
     *
     * @param app   - The main BookStoreApp controller
     * @param store - The central BookStore data model
     */
    public OwnerBooksPanel(BookStoreApp app, BookStore store) {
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
        // TOP PART: Book table (Book Name, Book Price)
        // ============================================================
        String[] columns = {"Book Name", "Book Price"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Owner cannot directly edit table cells
            }
        };

        bookTable = new JTable(tableModel);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(bookTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Books"));
        add(scrollPane, BorderLayout.CENTER);

        // ============================================================
        // MIDDLE PART: Add Book form (Name, Price, [Add] button)
        // ============================================================
        JPanel middlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        middlePanel.setBorder(BorderFactory.createTitledBorder("Add Book"));

        middlePanel.add(new JLabel("Name:"));
        nameField = new JTextField(12);
        middlePanel.add(nameField);

        middlePanel.add(new JLabel("Price:"));
        priceField = new JTextField(8);
        middlePanel.add(priceField);

        JButton addButton = new JButton("Add");
        middlePanel.add(addButton);

        // Feedback label for input validation errors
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

        // [Add]: validate inputs and add the book to the store
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAdd();
            }
        });

        // [Delete]: remove the selected book from the store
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
     * handleAdd - Validates the name and price inputs then adds the book to the store.
     * Displays an error message if the name is empty, price is invalid,
     * price is negative, or a book with the same name already exists.
     */
    private void handleAdd() {
        String name      = nameField.getText().trim();
        String priceText = priceField.getText().trim();

        // Validate: name must not be empty
        if (name.isEmpty()) {
            messageLabel.setText("Book name cannot be empty.");
            return;
        }

        // Validate: price must be a valid non-negative number
        double price;
        try {
            price = Double.parseDouble(priceText);
            if (price < 0) {
                messageLabel.setText("Price cannot be negative.");
                return;
            }
        } catch (NumberFormatException ex) {
            messageLabel.setText("Invalid price. Please enter a number.");
            return;
        }

        // Validate: no duplicate book names allowed (one copy per book rule)
        for (Book b : store.getBooks()) {
            if (b.getName().equalsIgnoreCase(name)) {
                messageLabel.setText("A book with this name already exists.");
                return;
            }
        }

        // All checks passed: add book to store and reload the table
        store.addBook(name, price);
        nameField.setText("");
        priceField.setText("");
        messageLabel.setText(" ");
        refresh();
    }

    /**
     * handleDelete - Removes the book at the selected table row from the store.
     * Shows an error if no row is currently selected.
     */
    private void handleDelete() {
        int selectedRow = bookTable.getSelectedRow();

        if (selectedRow == -1) {
            messageLabel.setText("Please select a book to delete.");
            return;
        }

        // Table rows and ArrayList indices are kept in sync by refresh()
        ArrayList<Book> books = store.getBooks();
        Book bookToDelete     = books.get(selectedRow);
        store.deleteBook(bookToDelete);

        messageLabel.setText(" ");
        refresh(); // Reload table to reflect the deletion
    }

    /**
     * refresh - Clears the table and repopulates it from current store data.
     * Called every time this panel is navigated to (via BookStoreApp.showScreen()).
     */
    public void refresh() {
        tableModel.setRowCount(0); // Remove all existing rows

        // Re-add every book from the store in order
        for (Book b : store.getBooks()) {
            tableModel.addRow(new Object[]{b.getName(), b.getPrice()});
        }
    }
}
