import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Budget rules:
 *  - spent > limit                      -> HIGH recommendation (budget exceeded)
 *  - usage >= warning threshold (%)     -> MEDIUM recommendation (approaching limit)
 *  - otherwise                          -> no recommendation
 * Spending is the sum of expense transactions of the budget's category and month.
 */
public class BudgetBasedRecommendationStrategy implements RecommendationStrategy {

    public static final BigDecimal DEFAULT_WARNING_THRESHOLD = new BigDecimal("80");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final BigDecimal warningThreshold; // percentage, 0 < t <= 100

    public BudgetBasedRecommendationStrategy() {
        this(DEFAULT_WARNING_THRESHOLD);
    }

    public BudgetBasedRecommendationStrategy(BigDecimal warningThreshold) {
        if (warningThreshold == null
                || warningThreshold.signum() <= 0
                || warningThreshold.compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException("warningThreshold must be in ]0, 100]");
        }
        this.warningThreshold = warningThreshold;
    }

    @Override
    public List<Recommendation> generateRecommendations(List<Budget> budgets,
                                                        List<FinancialGoal> goals,
                                                        List<Transaction> transactions) {
        List<Recommendation> result = new ArrayList<>();

        for (Budget budget : budgets) {
            BigDecimal limit = budget.getLimit();
            BigDecimal spent = BudgetManager.getTotalSpent(budget.getCategory(), budget.getMonth(), transactions);
            Category category = budget.getCategory();

            if (spent.compareTo(limit) > 0) {
                BigDecimal over = spent.subtract(limit);
                result.add(new Recommendation(
                        "Budget exceeded for " + budget.getMonth() + ": spent " + money(spent)
                                + " of " + money(limit) + " (over by " + money(over) + "). "
                                + "Review your " + category + " expenses and try to cut about "
                                + money(over) + " next month.",
                        category, Priority.HIGH));
            } else {
                BigDecimal usage = budget.getUsagePercentage(spent);
                if (usage.compareTo(warningThreshold) >= 0) {
                    BigDecimal left = limit.subtract(spent);
                    result.add(new Recommendation(
                            "You have used " + usage + "% of your " + category + " budget for "
                                    + budget.getMonth() + ". Only " + money(left)
                                    + " is left, so plan your remaining purchases carefully.",
                            category, Priority.MEDIUM));
                }
            }
        }
        return result;
    }


    private static String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
