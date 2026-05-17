import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Core ATM machine class.
 * Manages the user database, authentication flow, and main menu loop.
 */
public class ATM {

    // ── Constants ─────────────────────────────────────────────────────────────
    private static final int    MAX_PIN_ATTEMPTS = 3;
    private static final String BORDER = "╔" + repeat("═", 48) + "╗";
    private static final String BORDER_BOT = "╚" + repeat("═", 48) + "╝";
    private static final String SIDE = "║";
    private static final String DIVIDER = "  " + repeat("─", 44);

    // ── State ─────────────────────────────────────────────────────────────────
    private final Map<String, User> userDatabase;
    private final UserSession       session;
    private final Scanner           scanner;
    private       TransactionOperations transactions;

    // ── Constructor ───────────────────────────────────────────────────────────
    public ATM() {
        userDatabase = new HashMap<>();
        session      = new UserSession();
        scanner      = new Scanner(System.in);
        seedUsers();
    }

    /** Pre-loads a set of demo users into the ATM's in-memory store. */
    private void seedUsers() {
        // userId  |  PIN   | Account No.     | Name              | Balance
        addUser("U001", 1234, "ACC-100-2024", "Anish",    5000.00);
        addUser("U002", 5678, "ACC-200-2024", "Boby",     12500.00);
        addUser("U003", 9999, "ACC-300-2024", "Bibeke",     800.00);
        addUser("U004", 1111, "ACC-400-2024", "Barsh",        250000.00);
    }

    private void addUser(String userId, int pin, String accNo, String name, double balance) {
        BankAccount account = new BankAccount(accNo, name, balance);
        userDatabase.put(userId, new User(userId, pin, account));
    }

    // ── Entry Point ───────────────────────────────────────────────────────────

    /** Main application loop: login → menu → logout, repeat. */
    public void start() {
        printWelcomeBanner();

        while (true) {
            if (!session.isActive()) {
                boolean authenticated = authenticate();
                if (!authenticated) {
                    System.out.println();
                    System.out.println("    Card has been blocked after " + MAX_PIN_ATTEMPTS
                            + " incorrect attempts.");
                    System.out.println("  Please contact your bank. Goodbye!");
                    System.out.println();
                    break;
                }
                // Bind transaction operations to the new session
                transactions = new TransactionOperations(session, scanner);
                printPostLoginBanner();
            }

            showMainMenu();
            handleMenuChoice();

            if (!session.isActive()) {
                // User chose to log out — ask if they want to use the ATM again
                System.out.println();
                System.out.print("  Would you like to perform another transaction? (yes/no): ");
                String again = scanner.nextLine().trim().toLowerCase();
                if (!again.equals("yes") && !again.equals("y")) {
                    printGoodbyeBanner();
                    break;
                }
            }
        }

        scanner.close();
    }

    // ── Authentication ────────────────────────────────────────────────────────

    /**
     * Handles full authentication flow: user ID lookup + PIN verification.
     * Allows up to MAX_PIN_ATTEMPTS before locking out.
     * @return true if the user authenticated successfully
     */
    private boolean authenticate() {
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("    Please insert your card (enter User ID)");
        System.out.println(DIVIDER);
        System.out.print("  User ID : ");
        String userId = scanner.nextLine().trim();

        User user = userDatabase.get(userId);
        if (user == null) {
            System.out.println("    User ID not found. Transaction cancelled.");
            System.out.println(DIVIDER);
            return false;
        }

        // PIN verification loop
        for (int attempt = 1; attempt <= MAX_PIN_ATTEMPTS; attempt++) {
            System.out.printf("  Enter PIN (attempt %d/%d): ", attempt, MAX_PIN_ATTEMPTS);
            int pin = readPinSilently();

            if (user.verifyPin(pin)) {
                session.login(user);
                return true;
            }

            int remaining = MAX_PIN_ATTEMPTS - attempt;
            if (remaining > 0) {
                System.out.println("    Incorrect PIN. " + remaining + " attempt(s) remaining.");
            } else {
                System.out.println("    Incorrect PIN.");
            }
        }

        return false; // exhausted all attempts
    }

    /**
     * Reads a PIN from stdin. Masks input if a Console is available;
     * otherwise falls back to plain Scanner (works in IDEs/redirected streams).
     */
    private int readPinSilently() {
        java.io.Console console = System.console();
        String input;
        if (console != null) {
            char[] pinChars = console.readPassword(); // hides input
            input = new String(pinChars);
        } else {
            input = scanner.nextLine().trim();
        }
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1; // will never match a valid PIN
        }
    }

    // ── Main Menu ─────────────────────────────────────────────────────────────

    private void showMainMenu() {
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("    Main Menu");
        System.out.println(DIVIDER);
        System.out.println("  [1]  Check Balance");
        System.out.println("  [2]  Deposit Cash");
        System.out.println("  [3]  Withdraw Cash");
        System.out.println("  [4]  Transaction History");
        System.out.println("  [5]  Logout");
        System.out.println(DIVIDER);
        System.out.print("  Select an option: ");
    }

    private void handleMenuChoice() {
        String input = scanner.nextLine().trim();

        switch (input) {
            case "1":
                transactions.checkBalance();
                break;
            case "2":
                transactions.deposit();
                break;
            case "3":
                transactions.withdraw();
                break;
            case "4":
                transactions.showTransactionHistory();
                break;
            case "5":
                logout();
                break;
            default:
                System.out.println();
                System.out.println("    Invalid option. Please select 1–5.");
                break;
        }
    }

    private void logout() {
        String name = session.getCurrentUser().getAccount().getAccountHolder();
        session.logout();
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("    Thank you, " + name + "!");
        System.out.println("  You have been logged out successfully.");
        System.out.println("  Please take your card.");
        System.out.println(DIVIDER);
    }

    // ── Banners ───────────────────────────────────────────────────────────────

    private void printWelcomeBanner() {
        System.out.println();
        System.out.println(BORDER);
        System.out.println(SIDE + centred("", 48) + SIDE);
        System.out.println(SIDE + centred("🏧  JAVA ATM SIMULATOR", 48) + SIDE);
        System.out.println(SIDE + centred("Secure Banking at Your Fingertips", 48) + SIDE);
        System.out.println(SIDE + centred("", 48) + SIDE);
        System.out.println(BORDER_BOT);
        System.out.println();
        System.out.println("  Demo Accounts:");
        System.out.println("  ┌─────────┬──────┬───────────────────┬──────────────┐");
        System.out.println("  │ User ID │  PIN │ Name              │ Balance      │");
        System.out.println("  ├─────────┼──────┼───────────────────┼──────────────┤");
        System.out.println("  │  U001   │ 1234 │ Alice Johnson     │ $5,000.00    │");
        System.out.println("  │  U002   │ 5678 │ Bob Martinez      │ $12,500.00   │");
        System.out.println("  │  U003   │ 9999 │ Carol Nguyen      │ $800.00      │");
        System.out.println("  │  U004   │ 1111 │ David Kim         │ $250,000.00  │");
        System.out.println("  └─────────┴──────┴───────────────────┴──────────────┘");
    }

    private void printPostLoginBanner() {
        BankAccount acc = session.getCurrentAccount();
        System.out.println();
        System.out.println(DIVIDER);
        System.out.printf("  ✅  Welcome back, %s!%n", acc.getAccountHolder());
        System.out.printf("  Account: %s%n", acc.getAccountNumber());
        System.out.println(DIVIDER);
    }

    private void printGoodbyeBanner() {
        System.out.println();
        System.out.println(BORDER);
        System.out.println(SIDE + centred("", 48) + SIDE);
        System.out.println(SIDE + centred("Thank you for using Java ATM!", 48) + SIDE);
        System.out.println(SIDE + centred("Have a great day! 😊", 48) + SIDE);
        System.out.println(SIDE + centred("", 48) + SIDE);
        System.out.println(BORDER_BOT);
        System.out.println();
    }

    /** Pads text to fit a centred column of given width. */
    private static String centred(String text, int width) {
        if (text.length() >= width) return text;
        int totalPad = width - text.length();
        int leftPad  = totalPad / 2;
        int rightPad = totalPad - leftPad;
        return repeat(" ", leftPad) + text + repeat(" ", rightPad);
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
