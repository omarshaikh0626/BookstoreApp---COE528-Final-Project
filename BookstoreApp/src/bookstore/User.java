package bookstore;

/**
 * User.java
 * -----------------------------------------------------------------------
 * Abstract base class representing any user of the BookStore application.
 * Stores the shared attributes: username and password.
 * Extended by: Owner, Customer
 * -----------------------------------------------------------------------
 */
public class User {

    // Shared credentials for all user types
    private String username;
    private String password;

    /**
     * Constructor - Initializes username and password for this user.
     *
     * @param username - The user's login name
     * @param password - The user's login password
     */
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Returns the username of this user
    public String getUsername() {
        return username;
    }

    // Returns the password of this user
    public String getPassword() {
        return password;
    }
}
