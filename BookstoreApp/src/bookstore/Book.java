package bookstore;

/**
 * Book.java
 * -----------------------------------------------------------------------
 * Represents a single book in the bookstore inventory.
 * Each book has a unique name and a price.
 * Only one copy of each book is permitted in the system
 * (enforced by BookStore.addBook()).
 * -----------------------------------------------------------------------
 */
public class Book {

    private String name;
    private double price;

    /**
     * Constructor - Creates a book with the given name and price.
     *
     * @param name  - The book's title (must be unique in the store)
     * @param price - The book's price in CAD
     */
    public Book(String name, double price) {
        this.name = name;
        this.price = price;
    }

    // Returns the name/title of this book
    public String getName() {
        return name;
    }

    // Returns the price of this book in CAD
    public double getPrice() {
        return price;
    }
}
