import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Goal rules, based on the monthly surplus (income - expenses) of the most
 * recent month found in the transactions:
 *  - surplus <= 0                         -> HIGH (no capacity to save)
 *  - months needed to reach goal > 12     -> MEDIUM
 *  - otherwise                            -> LOW (on track)
 * Achieved goals are ignored.
 */
public class GoalBasedRecommendationStrategy implements RecommendationStrategy {

    private static final BigDecimal LONG_GOAL_MONTHS = new BigDecimal("12");

    @Override
    public List<Recommendation> generateRecommendations(List<Budget> budgets,
                                                        List<FinancialGoal> goals,
                                                        List<Transaction> transactions) {
        List<Recommendation> result = new ArrayList<>();
        if (transactions.isEmpty()) {
            return result; // no data, no reliable suggestion
        }

        YearMonth reference = transactions.stream()
                .map(t -> YearMonth.from(t.getDate()))
                .max(Comparator.naturalOrder())
                .get();
        BigDecimal surplus = calculateMonthlySurplus(transactions, reference);

        for (FinancialGoal goal : goals) {
            if (goal.isAchieved()) {
                continue;
            }
            BigDecimal remaining = goal.getRemainingAmount();

            if (surplus.signum() <= 0) {
                result.add(new Recommendation(
                        "Your expenses exceed your income in " + reference + " (balance "
                                + money(surplus) + "), so nothing can go toward the goal '"
                                + goal.getGoalName() + "' (" + money(remaining)
                                + " remaining). Reduce your spending to start saving.",
                        null, Priority.HIGH));
            } else {
                BigDecimal months = remaining.divide(surplus, 0, RoundingMode.CEILING);
                Priority priority = months.compareTo(LONG_GOAL_MONTHS) > 0
                        ? Priority.MEDIUM : Priority.LOW;
                result.add(new Recommendation(
                        "With a monthly surplus of " + money(surplus) + ", the goal '"
                                + goal.getGoalName() + "' (" + money(remaining) + " remaining) needs "
                                + months + " more month(s). Saving more each month would reach it sooner.",
                        null, priority));
            }
        }
        return result;
    }

    private BigDecimal calculateMonthlySurplus(List<Transaction> transactions, YearMonth month) {
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expenses = BigDecimal.ZERO;
        for (Transaction t : transactions) {
            if (!YearMonth.from(t.getDate()).equals(month)) {
                continue;
            }
            if (t instanceof IncomeTransaction) {
                income = income.add(t.getAmount().abs());
            } else if (t instanceof ExpenseTransaction) {
                expenses = expenses.add(t.getAmount().abs());
            }
        }
        return income.subtract(expenses);
    }

    private static String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
