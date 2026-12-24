import java.math.BigDecimal;
import java.util.Objects;

/** Flags expenses strictly above a single monetary threshold. */
public class ThresholdAnalysis implements SpendingAnalysisStrategy {
    private final BigDecimal threshold;

    public ThresholdAnalysis(BigDecimal threshold) {
        this.threshold = Objects.requireNonNull(threshold, "threshold");
        if (threshold.signum() < 0) throw new IllegalArgumentException("threshold cannot be negative");
    }
    public BigDecimal getThreshold() { return threshold; }
    @Override public boolean isUnusual(Transaction transaction) {
        Objects.requireNonNull(transaction, "transaction");
        return transaction instanceof ExpenseTransaction && transaction.getAmount().compareTo(threshold) > 0;
    }
    @Override public String describe(Transaction transaction) {
        return "exceeds the " + threshold.stripTrailingZeros().toPlainString() + " TND threshold";
    }
}
