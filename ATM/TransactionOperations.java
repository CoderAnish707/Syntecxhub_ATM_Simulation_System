import java.util.List;
import java.util.Scanner;

/**
 * Encapsulates all transaction-related operations that a user can perform
 * during an active ATM session.
 */
public class TransactionOperations {

    private static final String DIVIDER     = "  " + repeat("─", 44);
    private static final String THIN_DIV    = "  " + repeat("·", 44);

    private final UserSession session;
    private final Scanner     scanner;

    public TransactionOperations(UserSession session, Scanner scanner) {
        this.session = session;
        this.scanner = scanner;
    }

    // ─── Balance Inquiry ──────────────────────────────────────────────────────

    public void checkBalance() {
        BankAccount account = session.getCurrentAccount();
        System.out.println();
        System.out.println(DIVIDER);
        System.out.printf("  %-28s%n", "  💰  Account Balance");
        System.out.println(THIN_DIV);
        System.out.printf("  Account Holder : %s%n", account.getAccountHolder());
        System.out.printf("  Account No.    : %s%n", account.getAccountNumber());
        System.out.printf("  Available Bal. : $%,.2f%n", account.getBalance());
        System.out.println(DIVIDER);
    }

    // ─── Deposit ──────────────────────────────────────────────────────────────

    public void deposit() {
        BankAccount account = session.getCurrentAccount();
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("    Cash Deposit");
        System.out.println(THIN_DIV);

        double amount = promptAmount("  Enter deposit amount : $");
        if (amount <= 0) {
            System.out.println("   Invalid amount. Deposit cancelled.");
            System.out.println(DIVIDER);
            return;
        }

        if (account.deposit(amount)) {
            System.out.println(THIN_DIV);
            System.out.printf("    Deposited        : $%,.2f%n", amount);
            System.out.printf("    New Balance      : $%,.2f%n", account.getBalance());
        } else {
            System.out.println("    Deposit failed. Please try again.");
        }
        System.out.println(DIVIDER);
    }

    // ─── Withdrawal ───────────────────────────────────────────────────────────

    public void withdraw() {
        BankAccount account = session.getCurrentAccount();
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("    Cash Withdrawal");
        System.out.println(THIN_DIV);
        System.out.printf("  Available Balance : $%,.2f%n", account.getBalance());
        System.out.println(THIN_DIV);

        double amount = promptAmount("  Enter withdrawal amount : $");
        if (amount <= 0) {
            System.out.println("   Invalid amount. Withdrawal cancelled.");
            System.out.println(DIVIDER);
            return;
        }

        if (amount > account.getBalance()) {
            System.out.println(THIN_DIV);
            System.out.println("    Insufficient funds.");
            System.out.printf("  Available Balance : $%,.2f%n", account.getBalance());
        } else if (account.withdraw(amount)) {
            System.out.println(THIN_DIV);
            System.out.printf("    Dispensed       : $%,.2f%n", amount);
            System.out.printf("    Remaining Bal.  : $%,.2f%n", account.getBalance());
            System.out.println("  Please collect your cash.");
        } else {
            System.out.println("    Withdrawal failed. Please try again.");
        }
        System.out.println(DIVIDER);
    }

    // ─── Transaction History ──────────────────────────────────────────────────

    public void showTransactionHistory() {
        BankAccount   account = session.getCurrentAccount();
        List<String>  history = account.getTransactionHistory();

        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("    Transaction History");
        System.out.println(THIN_DIV);

        if (history.isEmpty()) {
            System.out.println("  No transactions recorded.");
        } else {
            for (int i = 0; i < history.size(); i++) {
                System.out.printf("  %2d. %s%n", i + 1, history.get(i));
            }
        }
        System.out.println(DIVIDER);
    }

    // ─── Helper ───────────────────────────────────────────────────────────────

    /**
     * Prompts the user for a monetary amount with exception handling.
     * Returns -1 if the input is invalid.
     */
    private double promptAmount(String prompt) {
        System.out.print(prompt);
        try {
            double value = Double.parseDouble(scanner.nextLine().trim());
            return (value > 0) ? value : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String repeat(String value, int count) {
        if (count <= 0) return "";
        StringBuilder sb = new StringBuilder(value.length() * count);
        for (int i = 0; i < count; i++) {
            sb.append(value);
        }
        return sb.toString();
    }
}
