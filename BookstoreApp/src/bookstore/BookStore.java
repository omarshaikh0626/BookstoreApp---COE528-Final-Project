package bookstore;

import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * BookStore.java
 * -----------------------------------------------------------------------
 * The central data model for the entire application.
 * Holds all Books and Customers in ArrayLists.
 *
 * RESPONSIBILITIES:
 *   - Add, delete, and retrieve Books and Customers
 *   - Enforce the one-copy-per-book and unique-username rules
 *   - Load data from books.txt and customers.txt on startup
 *   - Save data to books.txt and customers.txt on app close
 *
 * FILE FORMATS:
 *   books.txt     -> one line per book:     bookName,price
 *   customers.txt -> one line per customer: username,password,points
 * -----------------------------------------------------------------------
 */
public class BookStore {

    // All books currently in the store
    private ArrayList<Book> books;

    // All registered customers
    private ArrayList<Customer> customers;

    // Persistence file names (created in the NetBeans project working directory)
    private static final String BOOKS_FILE     = "books.txt";
    private static final String CUSTOMERS_FILE = "customers.txt";

    /**
     * Constructor - Initializes empty books and customers lists.
     */
    public BookStore() {
        books     = new ArrayList<>();
        customers = new ArrayList<>();
    }

    // =====================================================================
    // Book Management
    // =====================================================================

    /**
     * addBook - Adds a new book to the inventory.
     * Enforces the one-copy rule: duplicate book names (case-insensitive) are rejected.
     *
     * @param name  - Title of the book to add
     * @param price - Price of the book in CAD
     */
    public void addBook(String name, double price) {
        // Prevent duplicate book names
        for (Book b : books) {
            if (b.getName().equalsIgnoreCase(name)) {
                return; // Duplicate detected, silently reject
            }
        }
        books.add(new Book(name, price));
    }

    /**
     * deleteBook - Removes the specified Book object from the inventory.
     *
     * @param book - The Book instance to remove
     */
    public void deleteBook(Book book) {
        books.remove(book);
    }

    /**
     * getBooks - Returns the full list of books currently in the store.
     *
     * @return ArrayList of all Book objects
     */
    public ArrayList<Book> getBooks() {
        return books;
    }

    // =====================================================================
    // Customer Management
    // =====================================================================

    /**
     * addCustomer - Registers a new customer with 0 points.
     * Rejects duplicate usernames (case-insensitive).
     *
     * @param username - New customer's login name
     * @param password - New customer's login password
     */
    public void addCustomer(String username, String password) {
        // Prevent duplicate usernames
        for (Customer c : customers) {
            if (c.getUsername().equalsIgnoreCase(username)) {
                return; // Duplicate username, silently reject
            }
        }
        customers.add(new Customer(username, password)); // Starts with 0 points, Silver
    }

    /**
     * deleteCustomer - Removes the specified Customer object from the system.
     *
     * @param customer - The Customer instance to remove
     */
    public void deleteCustomer(Customer customer) {
        customers.remove(customer);
    }

    /**
     * getCustomers - Returns the full list of registered customers.
     *
     * @return ArrayList of all Customer objects
     */
    public ArrayList<Customer> getCustomers() {
        return customers;
    }

    /**
     * findCustomer - Searches for a customer by exact username and password match.
     * Used by the login screen to authenticate customer credentials.
     *
     * @param username - Username entered at the login screen
     * @param password - Password entered at the login screen
     * @return The matching Customer object, or null if not found
     */
    public Customer findCustomer(String username, String password) {
        for (Customer c : customers) {
            if (c.getUsername().equals(username) && c.getPassword().equals(password)) {
                return c;
            }
        }
        return null; // No match found
    }

    // =====================================================================
    // File I/O - Data Persistence
    // =====================================================================

    /**
     * loadData - Reads books.txt and customers.txt and populates the in-memory lists.
     * Called ONCE at application startup (BookStoreApp constructor).
     * If either file does not exist (first run), that list simply stays empty.
     */
    public void loadData() {
        // --- Load books ---
        // Expected line format: bookName,price
        try (BufferedReader br = new BufferedReader(new FileReader(BOOKS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    String name  = parts[0].trim();
                    double price = Double.parseDouble(parts[1].trim());
                    books.add(new Book(name, price));
                }
            }
        } catch (IOException e) {
            // File not found on first run is expected; no action needed
        }

        // --- Load customers ---
        // Expected line format: username,password,points
        try (BufferedReader br = new BufferedReader(new FileReader(CUSTOMERS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String username = parts[0].trim();
                    String password = parts[1].trim();
                    int    points   = Integer.parseInt(parts[2].trim());
                    // Use the 3-argument constructor to restore points and state
                    customers.add(new Customer(username, password, points));
                }
            }
        } catch (IOException e) {
            // File not found on first run is expected; no action needed
        }
    }

    /**
     * saveData - Writes all current books and customers to their respective files.
     * Called when the user clicks the [x] close button (via WindowListener in BookStoreApp).
     * Overwrites any existing file contents entirely with the current data.
     */
    public void saveData() {
        // --- Save books to books.txt ---
        // Format: bookName,price
        try (PrintWriter pw = new PrintWriter(new FileWriter(BOOKS_FILE))) {
            for (Book b : books) {
                pw.println(b.getName() + "," + b.getPrice());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // --- Save customers to customers.txt ---
        // Format: username,password,points
        try (PrintWriter pw = new PrintWriter(new FileWriter(CUSTOMERS_FILE))) {
            for (Customer c : customers) {
                pw.println(c.getUsername() + "," + c.getPassword() + "," + c.getPoints());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
