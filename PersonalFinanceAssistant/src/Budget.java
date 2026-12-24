
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.Objects;

/** One category spending limit for one month. Actual spending is supplied by transactions. */
public class Budget {
    private final Category category;
    private final YearMonth month;
    private BigDecimal limit;

    public Budget(Category category, YearMonth month, BigDecimal limit) {
        this.category = Objects.requireNonNull(category, "Category is required");
        this.month = Objects.requireNonNull(month, "Month is required");
        setLimit(limit);
    }

    public Category getCategory() { return category; }
    public YearMonth getMonth() { return month; }
    public BigDecimal getLimit() { return limit; }

    public void setLimit(BigDecimal newLimit) {
        if (newLimit == null || newLimit.signum() <= 0) {
            throw new IllegalArgumentException("Budget limit must be positive");
        }
        this.limit = newLimit;
    }

    public BigDecimal getRemaining(BigDecimal spent) {
        validateSpent(spent);
        return limit.subtract(spent);
    }

    public BigDecimal getUsagePercentage(BigDecimal spent) {
        validateSpent(spent);
        return spent.multiply(BigDecimal.valueOf(100))
                    .divide(limit, 2, RoundingMode.HALF_UP);
    }

    public boolean isExceeded(BigDecimal spent) {
        validateSpent(spent);
        return spent.compareTo(limit) > 0;
    }

    private static void validateSpent(BigDecimal spent) {
        if (spent == null || spent.signum() < 0) {
            throw new IllegalArgumentException("Spending must be non-negative");
        }
    }
}
