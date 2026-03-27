package bookstore;

/**
 * Owner.java
 * -----------------------------------------------------------------------
 * Extends User. Represents the single store owner.
 *
 * Credentials are fixed: username = "admin", password = "admin".
 * The Owner can manage book inventory and customer accounts through
 * the BookStore data model.
 *
 * Note: There is only ONE owner in this system. The GUI (OwnerBooksPanel,
 * OwnerCustomersPanel) calls BookStore methods directly, but this class
 * provides the Owner-specific method signatures as shown in the class diagram.
 * -----------------------------------------------------------------------
 */
public class Owner extends User {

    /**
     * Constructor - Owner always uses fixed admin credentials.
     */
    public Owner() {
        super("admin", "admin");
    }

    /**
     * addBook - Adds a book with the given name and price to the store.
     *
     * @param store - The BookStore data model
     * @param name  - Book title to add
     * @param price - Book price in CAD
     */
    public void addBook(BookStore store, String name, double price) {
        store.addBook(name, price);
    }

    /**
     * deleteBook - Removes a specific book from the store.
     *
     * @param store - The BookStore data model
     * @param book  - The Book object to remove
     */
    public void deleteBook(BookStore store, Book book) {
        store.deleteBook(book);
    }

    /**
     * addCustomer - Registers a new customer with the given credentials.
     *
     * @param store    - The BookStore data model
     * @param username - New customer's username
     * @param password - New customer's password
     */
    public void addCustomer(BookStore store, String username, String password) {
        store.addCustomer(username, password);
    }

    /**
     * deleteCustomer - Removes a specific customer from the store.
     *
     * @param store    - The BookStore data model
     * @param customer - The Customer object to remove
     */
    public void deleteCustomer(BookStore store, Customer customer) {
        store.deleteCustomer(customer);
    }
}
