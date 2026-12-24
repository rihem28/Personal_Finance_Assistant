import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class Transaction {
    private final int transactionId;
    private final BigDecimal amount;
    private final LocalDate date;
    private final String description;
    private final Category category;

    protected Transaction(int transactionId, BigDecimal amount, LocalDate date,
                          String description, Category category) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Date must not be null.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date cannot be in the future.");
        }
        this.transactionId = transactionId;
        this.amount = amount;
        this.date = date;
        this.description = (description == null) ? "" : description;
        this.category = (category == null) ? Category.OTHER : category;
    }

    public int getTransactionId() { return transactionId; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }

    /** Positive for income, negative for expenses. */
    public abstract BigDecimal getSignedAmount();

    @Override
    public String toString() {
        return String.format("#%d | %s | %-8s | %10s | %s",
                transactionId, date, category, getSignedAmount(), description);
    }
}
