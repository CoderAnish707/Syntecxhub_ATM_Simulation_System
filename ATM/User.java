/**
 * Represents an ATM user with credentials and an associated bank account.
 * PIN is stored as an integer and never exposed as a raw field.
 */
public class User {

    private final String userId;
    private final int pin;
    private final BankAccount account;

    public User(String userId, int pin, BankAccount account) {
        this.userId  = userId;
        this.pin     = pin;
        this.account = account;
    }

    public String      getUserId()  { return userId; }
    public BankAccount getAccount() { return account; }

    /** Returns true only when the supplied PIN matches. */
    public boolean verifyPin(int enteredPin) {
        return this.pin == enteredPin;
    }
}
