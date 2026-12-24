
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Manages budgets for ONE account; the app creates one manager per account. */
public class BudgetManager {
    private final ArrayList<Budget> budgets = new ArrayList<>();

    public BudgetManager() { }

    public void addBudget(Budget budget) {
        Objects.requireNonNull(budget, "Budget is required");
        if (findBudget(budget.getCategory(), budget.getMonth()) != null) {
            throw new IllegalArgumentException("A budget already exists for this category and month");
        }
        budgets.add(budget);
    }

    /** Returns null if the budget does not exist (as agreed for this starter). */
    public Budget findBudget(Category category, YearMonth month) {
        Objects.requireNonNull(category, "Category is required");
        Objects.requireNonNull(month, "Month is required");
        for (Budget budget : budgets) {
            if (budget.getCategory() == category && budget.getMonth().equals(month)) {
                return budget;
            }
        }
        return null;
    }

    public List<Budget> getBudgets() {
        return Collections.unmodifiableList(budgets);
    }

    public boolean removeBudget(Category category, YearMonth month) {
        Objects.requireNonNull(category, "Category is required");
        Objects.requireNonNull(month, "Month is required");
        return budgets.removeIf(b -> b.getCategory() == category && b.getMonth().equals(month));
    }

    /** Uses the Transaction API: getDate, getCategory, getAmount, ExpenseTransaction. */
    public static BigDecimal getTotalSpent(Category category, YearMonth month,
                                    List<Transaction> transactions) {
        Objects.requireNonNull(category, "Category is required");
        Objects.requireNonNull(month, "Month is required");
        Objects.requireNonNull(transactions, "Transactions are required");
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            Objects.requireNonNull(transaction, "Transaction entry cannot be null");
            if (transaction instanceof ExpenseTransaction
                    && transaction.getCategory() == category
                    && YearMonth.from(transaction.getDate()).equals(month)) {
                total = total.add(transaction.getAmount());
            }
        }
        return total;
    }
}
