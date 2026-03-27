package bookstore;

/**
 * SilverState.java
 * -----------------------------------------------------------------------
 * Concrete State in the State Design Pattern.
 *
 * ROLE IN PATTERN: Concrete State
 *   - Represents the "Silver" status: customers with fewer than 1000 points.
 *   - When a customer earns enough points to reach 1000, the Customer (Context)
 *     calls updateState(), which replaces this object with a GoldState instance.
 * -----------------------------------------------------------------------
 */
public class SilverState implements State {

    /**
     * getStatus - Returns "Silver" as this customer's current status label.
     */
    @Override
    public String getStatus() {
        return "Silver";
    }
}
