import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a bank account with balance management and transaction history.
 * Encapsulates all account data and provides controlled access via methods.
 */
public class BankAccount {

    private final String accountNumber;
    private final String accountHolder;
    private double balance;
    private final List<String> transactionHistory;

    public BankAccount(String accountNumber, String accountHolder, double initialBalance) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.balance = initialBalance;
        this.transactionHistory = new ArrayList<>();
        transactionHistory.add("Account opened with initial balance: $" + String.format("%.2f", initialBalance));
    }

    // Getters (no direct setters — balance is modified only via deposit/withdraw)
    public String getAccountNumber() { return accountNumber; }
    public String getAccountHolder()  { return accountHolder; }
    public double getBalance()        { return balance; }

    /**
     * Deposits a positive amount into the account.
     * @return true on success, false if amount is invalid
     */
    public boolean deposit(double amount) {
        if (amount <= 0) return false;
        balance += amount;
        transactionHistory.add(String.format("DEPOSIT   + $%,.2f  |  Balance: $%,.2f", amount, balance));
        return true;
    }

    /**
     * Withdraws an amount from the account if funds are sufficient.
     * @return true on success, false if amount is invalid or insufficient funds
     */
    public boolean withdraw(double amount) {
        if (amount <= 0) return false;
        if (amount > balance) return false;
        balance -= amount;
        transactionHistory.add(String.format("WITHDRAWAL - $%,.2f  |  Balance: $%,.2f", amount, balance));
        return true;
    }

    /** Returns an unmodifiable copy of the transaction history. */
    public List<String> getTransactionHistory() {
        return Collections.unmodifiableList(new ArrayList<>(transactionHistory));
    }
}
