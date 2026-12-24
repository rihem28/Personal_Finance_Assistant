import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

final class FinanceOperations {
    private FinanceOperations() {}
    static Transaction transaction(boolean income, int id, BigDecimal amount, LocalDate date,
            String description, Category category, TransactionCategorizationStrategy strategy) {
        if (category == null) {
            Transaction draft = income ? new IncomeTransaction(id, amount, date, description, Category.OTHER)
                    : new ExpenseTransaction(id, amount, date, description, Category.OTHER);
            category = Objects.requireNonNull(strategy.categorize(draft), "Category required");
        }
        return income ? new IncomeTransaction(id, amount, date, description, category)
                : new ExpenseTransaction(id, amount, date, description, category);
    }
    static void addGoal(List<FinancialGoal> goals, FinancialGoal goal) {
        if (goals.stream().anyMatch(g -> g.getGoalName().equalsIgnoreCase(goal.getGoalName())))
            throw new IllegalArgumentException("Goal name already exists");
        goals.add(goal);
    }
    static void addSavings(List<FinancialGoal> goals, String name, BigDecimal amount) {
        FinancialGoal goal = goals.stream().filter(g -> g.getGoalName().equalsIgnoreCase(name))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Goal not found"));
        goal.addSavings(amount);
    }
}
