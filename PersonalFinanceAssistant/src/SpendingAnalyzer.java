import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Aggregates spending and detects unusual expenses using a replaceable strategy. */
public class SpendingAnalyzer {
    private SpendingAnalysisStrategy analysisStrategy;

    public SpendingAnalyzer(SpendingAnalysisStrategy strategy) { setAnalysisStrategy(strategy); }
    public void setAnalysisStrategy(SpendingAnalysisStrategy strategy) {
        this.analysisStrategy = Objects.requireNonNull(strategy, "strategy");
    }
    public BigDecimal totalExpenses(List<Transaction> transactions) {
        Objects.requireNonNull(transactions, "transactions");
        return transactions.stream().filter(t -> t instanceof ExpenseTransaction)
                .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public BigDecimal totalByCategory(List<Transaction> transactions, Category category) {
        Objects.requireNonNull(transactions, "transactions");
        Objects.requireNonNull(category, "category");
        return transactions.stream().filter(t -> t instanceof ExpenseTransaction)
                .filter(t -> t.getCategory() == category)
                .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public BigDecimal totalByMonth(List<Transaction> transactions, YearMonth month) {
        Objects.requireNonNull(transactions, "transactions");
        Objects.requireNonNull(month, "month");
        return transactions.stream().filter(t -> t instanceof ExpenseTransaction)
                .filter(t -> YearMonth.from(t.getDate()).equals(month))
                .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public List<SpendingAlert> analyzeTransactions(List<Transaction> transactions) {
        Objects.requireNonNull(transactions, "transactions");
        List<SpendingAlert> alerts = new ArrayList<>();
        for (Transaction t : transactions) {
            if (analysisStrategy.isUnusual(t)) {
                alerts.add(new SpendingAlert(t,
                        "Unusual " + t.getCategory() + " expense of " + t.getAmount()
                                + " on " + t.getDate() + " (" + t.getDescription() + "): " + analysisStrategy.describe(t),
                        AlertSeverity.HIGH));
            }
        }
        return alerts;
    }
    public BigDecimal totalIncome(List<Transaction> transactions) {
        Objects.requireNonNull(transactions, "transactions");
        return transactions.stream().filter(t -> t instanceof IncomeTransaction)
                .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public List<SpendingAlert> analyzeBudgets(List<Budget> budgets, List<Transaction> transactions) {
        List<SpendingAlert> alerts = new ArrayList<>();
        for (Budget b : budgets) {
            BigDecimal spent = BudgetManager.getTotalSpent(b.getCategory(), b.getMonth(), transactions);
            if (b.isExceeded(spent)) alerts.add(new SpendingAlert("Budget exceeded for " + b.getCategory()
                    + " (" + b.getMonth() + "): spent " + spent + " TND of " + b.getLimit()
                    + " TND; over by " + spent.subtract(b.getLimit()) + " TND", AlertSeverity.HIGH));
        }
        return alerts;
    }
}
