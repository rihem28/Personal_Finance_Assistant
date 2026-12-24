import java.math.BigDecimal;
import java.util.ArrayList;

public class Account {
    private final int accountId;
    private final String name;
    private BigDecimal balance;
    private final ArrayList<Transaction> transactions;

    public Account(int accountId, String name, BigDecimal initialBalance) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Account name must not be empty.");
        }
        if (initialBalance == null) {
            throw new IllegalArgumentException("Initial balance must not be null.");
        }
        this.accountId = accountId;
        this.name = name;
        this.balance = initialBalance;
        this.transactions = new ArrayList<>();
    }

    public void addTransaction(Transaction t) {
        if (t == null) {
            throw new IllegalArgumentException("Transaction must not be null.");
        }
        transactions.add(t);
        balance = balance.add(t.getSignedAmount());
    }

    public BigDecimal getBalance() { return balance; }

    /** Returns a copy so callers cannot modify the internal list. */
    public ArrayList<Transaction> getTransactions() { return new ArrayList<>(transactions); }

    public int getAccountId() { return accountId; }
    public String getName() { return name; }
}
