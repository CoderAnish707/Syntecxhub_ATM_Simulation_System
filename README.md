# 🏧 Java ATM Simulation System

A fully object-oriented, console-based ATM simulator written in Java (compatible with Java 8+).

---

## 📁 Project Structure

```
ATM/
├── Main.java                  ← Entry point
├── ATM.java                   ← Core machine: auth flow & menu loop
├── BankAccount.java           ← Encapsulates balance & transaction history
├── User.java                  ← Credentials + linked BankAccount
├── UserSession.java           ← Session state management
├── TransactionOperations.java ← Balance / Deposit / Withdraw / History
└── README.md
```

---

## 🗂️ Class Diagram

```
        ┌──────────────┐
        │     Main     │
        └──────┬───────┘
               │ creates
        ┌──────▼───────┐       manages      ┌───────────────┐
        │     ATM      ├───────────────────►│  UserSession  │
        │              │                    └───────┬───────┘
        │ Map<id,User> │                            │ holds
        └──────┬───────┘                    ┌───────▼───────┐
               │ uses                       │     User      │
        ┌──────▼──────────────┐             └───────┬───────┘
        │ TransactionOperations│                    │ has-a
        └─────────────────────┘            ┌────────▼──────┐
                                           │  BankAccount  │
                                           │  + history[]  │
                                           └───────────────┘
```

---

## 🚀 How to Compile and Run

**Prerequisites:** Java 8 or higher (JDK)

If your `javac` is newer than your `java` runtime (common on Windows), compile targeting Java 8 bytecode.

```bash
# 1. Navigate to the ATM directory
cd ATM

# 2. Compile all source files
javac --release 8 *.java

# 3. Run the application
java Main
```

To confirm your versions:

```bash
java -version
javac -version
```

> **Tip:** On Windows, use `javac *.java` in Command Prompt or PowerShell.

---

## 👤 Demo Accounts

| User ID | PIN  | Account Holder | Starting Balance |
|---------|------|----------------|-----------------|
| U001    | 1234 | Alice Johnson  | $5,000.00        |
| U002    | 5678 | Bob Martinez   | $12,500.00       |
| U003    | 9999 | Carol Nguyen   | $800.00          |
| U004    | 1111 | David Kim      | $250,000.00      |

---

## ✨ Features

| Feature                    | Implemented |
|----------------------------|-------------|
| PIN authentication         | ✅           |
| Max 3 PIN attempts         | ✅           |
| Card lockout after 3 fails | ✅           |
| Check balance              | ✅           |
| Deposit cash               | ✅           |
| Withdraw cash              | ✅           |
| Insufficient funds check   | ✅           |
| Transaction history        | ✅           |
| Multi-user support         | ✅           |
| Session state management   | ✅           |
| Safe logout                | ✅           |
| Input validation           | ✅           |
| Exception handling         | ✅           |
| PIN masking (real terminal)| ✅           |
| Pretty CLI UI with borders | ✅           |

---

## 🎮 Sample Session

```
╔════════════════════════════════════════════════╗
║                                                ║
║           🏧  JAVA ATM SIMULATOR               ║
║        Secure Banking at Your Fingertips       ║
║                                                ║
╚════════════════════════════════════════════════╝

  ──────────────────────────────────────────────
  🔐  Please insert your card (enter User ID)
  ──────────────────────────────────────────────
  User ID : U001
  Enter PIN (attempt 1/3): ****

  ──────────────────────────────────────────────
  ✅  Welcome back, Alice Johnson!
  Account: ACC-100-2024
  ──────────────────────────────────────────────

  🏧  Main Menu
  ──────────────────────────────────────────────
  [1]  Check Balance
  [2]  Deposit Cash
  [3]  Withdraw Cash
  [4]  Transaction History
  [5]  Logout
  ──────────────────────────────────────────────
  Select an option: 1

  ──────────────────────────────────────────────
  💰  Account Balance
  ··············································
  Account Holder : Alice Johnson
  Account No.    : ACC-100-2024
  Available Bal. : $5,000.00
  ──────────────────────────────────────────────
```

---

## 🏗️ OOP Concepts Demonstrated

| Concept         | Where Used                                              |
|-----------------|---------------------------------------------------------|
| **Classes**     | `ATM`, `BankAccount`, `User`, `UserSession`, `TransactionOperations` |
| **Objects**     | Instantiated in `ATM` constructor and `Main`            |
| **Encapsulation** | Private fields + public getters; balance only changes via `deposit()`/`withdraw()` |
| **Methods**     | All logic organised into focused, single-responsibility methods |
| **Collections** | `HashMap<String, User>` for multi-user support; `ArrayList` for history |
| **Exception Handling** | `try/catch` on all numeric input parsing       |
| **Switch-case** | Menu navigation via classic switch-case                |
| **Loops**       | Main session loop + PIN attempt loop                    |
| **Constants**   | `MAX_PIN_ATTEMPTS`, display strings via `static final`  |

---

## 🔒 Security Notes

- PINs are stored as `int` — never exposed as raw strings
- `BankAccount` balance has no public setter; only `deposit()`/`withdraw()` modify it
- Session is cleared on logout (`currentUser = null`, `active = false`)
- When run in a real terminal (not an IDE), PIN input is masked via `Console.readPassword()`
- After 3 failed PIN attempts, the user is permanently locked out for that run
