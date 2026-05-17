/**
 * Manages the lifecycle of a single ATM session.
 * Tracks the authenticated user and whether the session is active.
 */
public class UserSession {

    private User    currentUser;
    private boolean active;

    public UserSession() {
        this.currentUser = null;
        this.active      = false;
    }

    /** Called when a user successfully authenticates. */
    public void login(User user) {
        this.currentUser = user;
        this.active      = true;
    }

    /** Called when the user chooses to log out. */
    public void logout() {
        this.currentUser = null;
        this.active      = false;
    }

    public boolean isActive()       { return active; }
    public User    getCurrentUser() { return currentUser; }

    /**
     * Convenience: returns the BankAccount of the logged-in user,
     * or null if no session is active.
     */
    public BankAccount getCurrentAccount() {
        return active ? currentUser.getAccount() : null;
    }
}
