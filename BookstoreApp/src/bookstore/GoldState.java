package bookstore;

/**
 * GoldState.java
 * -----------------------------------------------------------------------
 * Concrete State in the State Design Pattern.
 *
 * ROLE IN PATTERN: Concrete State
 *   - Represents the "Gold" status: customers with 1000 or more points.
 *   - When a customer's points drop below 1000 (after redemption), the
 *     Customer (Context) calls updateState(), which replaces this object
 *     with a SilverState instance.
 * -----------------------------------------------------------------------
 */
public class GoldState implements State {

    /**
     * getStatus - Returns "Gold" as this customer's current status label.
     */
    @Override
    public String getStatus() {
        return "Gold";
    }
}
