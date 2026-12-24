import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/** Applies a separately configurable expense threshold to each category. */
public class CategoryThresholdAnalysis implements SpendingAnalysisStrategy {
    private final Map<Category, BigDecimal> categoryThresholds = new EnumMap<>(Category.class);

    public void setThreshold(Category category, BigDecimal threshold) {
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(threshold, "threshold");
        if (threshold.signum() < 0) throw new IllegalArgumentException("threshold cannot be negative");
        categoryThresholds.put(category, threshold);
    }
    @Override public boolean isUnusual(Transaction transaction) {
        Objects.requireNonNull(transaction, "transaction");
        if (!(transaction instanceof ExpenseTransaction)) return false;
        BigDecimal limit = categoryThresholds.get(transaction.getCategory());
        return limit != null && transaction.getAmount().compareTo(limit) > 0;
    }
    @Override public String describe(Transaction transaction) {
        BigDecimal limit = categoryThresholds.get(transaction.getCategory());
        return limit == null ? "no threshold configured" : "exceeds the " + limit.toPlainString() + " TND threshold for " + transaction.getCategory();
    }
}
