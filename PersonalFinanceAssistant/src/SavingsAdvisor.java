import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Delegates to the active {@link RecommendationStrategy} and returns the
 * recommendations ordered by priority (HIGH first). The strategy can be
 * replaced at runtime.
 */
public class SavingsAdvisor {

    private RecommendationStrategy recommendationStrategy;

    public SavingsAdvisor(RecommendationStrategy recommendationStrategy) {
        this.recommendationStrategy =
                Objects.requireNonNull(recommendationStrategy, "strategy must not be null");
    }

    public List<Recommendation> generateRecommendations(List<Budget> budgets,
                                                        List<FinancialGoal> goals,
                                                        List<Transaction> transactions) {
        Objects.requireNonNull(budgets, "budgets must not be null");
        Objects.requireNonNull(goals, "goals must not be null");
        Objects.requireNonNull(transactions, "transactions must not be null");

        List<Recommendation> result = new ArrayList<>(
                recommendationStrategy.generateRecommendations(budgets, goals, transactions));
        result.sort(Comparator.comparingInt(r -> r.getPriority().ordinal()));
        return result;
    }

    public void setRecommendationStrategy(RecommendationStrategy recommendationStrategy) {
        this.recommendationStrategy =
                Objects.requireNonNull(recommendationStrategy, "strategy must not be null");
    }

    public RecommendationStrategy getRecommendationStrategy() {
        return recommendationStrategy;
    }

}
