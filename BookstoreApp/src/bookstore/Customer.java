package bookstore;

/**
 * Customer.java
 * -----------------------------------------------------------------------
 * Extends User. Acts as the CONTEXT class in the State Design Pattern.
 *
 * ROLE IN PATTERN: Context
 *   - Holds a reference to the current State object (GoldState or SilverState).
 *   - Delegates the getStatus() call to that State object.
 *   - Calls updateState() after every transaction to transition states
 *     if the point threshold (1000) has been crossed.
 *
 * KEY RULES:
 *   - 10 points earned per $1 CAD spent
 *   - 100 points redeemed = $1 CAD discount
 *   - When redeeming, ALL available points are used (if possible)
 *   - Transaction cost can never drop below $0
 *   - Silver status: < 1000 points | Gold status: >= 1000 points
 * -----------------------------------------------------------------------
 */
public class Customer extends User {

    private int points;

    // Current state object - the State Design Pattern delegation target
    private State state;

    /**
     * Constructor for a brand-new customer (starts with 0 points, Silver status).
     *
     * @param username - Customer's login name
     * @param password - Customer's login password
     */
    public Customer(String username, String password) {
        super(username, password);
        this.points = 0;
        this.state = new SilverState(); // All new customers begin as Silver
    }

    /**
     * Constructor used when loading a customer from file.
     * Restores the customer's saved point total and derives the correct state.
     *
     * @param username - Customer's login name
     * @param password - Customer's login password
     * @param points   - Previously saved point total
     */
    public Customer(String username, String password, int points) {
        super(username, password);
        this.points = points;
        updateState(); // Derive the correct state from the loaded point total
    }

    // Returns the customer's current point total
    public int getPoints() {
        return points;
    }

    // Sets points directly - used when loading data from file
    public void setPoints(int points) {
        this.points = points;
    }

    /**
     * getStatus - Returns the customer's status label by delegating to the State object.
     * This is the State Design Pattern in action: the Customer does not decide
     * its own status string; the current State object does.
     *
     * @return "Gold" or "Silver"
     */
    public String getStatus() {
        return state.getStatus();
    }

    // Allows the state to be set directly (used if needed externally)
    public void setState(State state) {
        this.state = state;
    }

    /**
     * updateState - Transitions between GoldState and SilverState based on points.
     * Called after every transaction to keep the state consistent.
     *
     * STATE TRANSITIONS:
     *   points >= 1000 -> GoldState
     *   points <  1000 -> SilverState
     */
    public void updateState() {
        if (points >= 1000) {
            state = new GoldState();
        } else {
            state = new SilverState();
        }
    }

    /**
     * buyBooks - Processes a regular purchase with no point redemption.
     * Earns 10 points for every $1 CAD of the total cost.
     * Updates the state after the transaction.
     *
     * EXAMPLE: $700 purchase -> earn 7000 points
     *
     * @param totalCost - Sum of all selected books' prices (no tax)
     * @return The total cost unchanged (no discount applied)
     */
    public double buyBooks(double totalCost) {
        // Earn 10 points per dollar spent
        int pointsEarned = (int)(totalCost * 10);
        points += pointsEarned;

        // Check if the state needs to transition (Silver <-> Gold)
        updateState();

        return totalCost;
    }

    /**
     * redeemAndBuy - Processes a purchase where the customer redeems ALL points.
     * 100 points = $1 CAD off the transaction cost.
     * The final cost cannot fall below $0.
     * Earns 10 points per $1 of the actual amount paid after redemption.
     * Updates the state after the transaction.
     *
     * EXAMPLE: 7000 points, $50 book -> discount = min($70, $50) = $50
     *          TC = $0, points used = 5000, points remaining = 2000
     *
     * EXAMPLE: 2000 points, $100 book -> discount = min($20, $100) = $20
     *          TC = $80, points used = 2000, points earned = 800
     *          final points = 0 + 800 = 800
     *
     * @param totalCost - Sum of all selected books' prices (no tax)
     * @return The final transaction cost after point redemption
     */
    public double redeemAndBuy(double totalCost) {
        // Maximum possible dollar discount from current points (100 pts = $1)
        int maxDiscountCad = points / 100;

        // The actual discount cannot exceed the total cost (TC must stay >= 0)
        double actualDiscount = Math.min(maxDiscountCad, totalCost);

        // Deduct the points that were used for the discount
        int pointsUsed = (int)(actualDiscount * 100);
        points -= pointsUsed;

        // Calculate what the customer actually pays
        double finalCost = totalCost - actualDiscount;
        if (finalCost < 0) finalCost = 0; // Safety clamp

        // Earn new points based on the amount actually paid
        int pointsEarned = (int)(finalCost * 10);
        points += pointsEarned;

        // Check if the state needs to transition after this transaction
        updateState();

        return finalCost;
    }
}
