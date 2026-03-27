package bookstore;

/**
 * State.java
 * -----------------------------------------------------------------------
 * Interface for the State Design Pattern used in this bookstore system.
 *
 * ROLE IN PATTERN: State (Interface)
 *   - Defines the contract that all concrete customer status states must follow.
 *   - Concrete implementations: GoldState, SilverState
 *   - Context class: Customer (holds a reference to the current State object)
 *
 * The State Pattern allows a Customer object to change its behavior
 * (i.e., its status label) when its internal point total crosses a threshold,
 * without using if/else chains scattered throughout the code.
 * -----------------------------------------------------------------------
 */
public interface State {

    /**
     * getStatus - Returns the string label for this customer status state.
     * @return "Gold" or "Silver" depending on the concrete implementation
     */
    String getStatus();
}
