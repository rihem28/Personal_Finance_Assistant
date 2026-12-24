import java.util.List;

/**
 * Strategy interface: each implementation applies its own transparent rules
 * to produce savings recommendations. New strategies can be added without
 * changing {@link SavingsAdvisor}.
 */
public interface RecommendationStrategy {

    List<Recommendation> generateRecommendations(List<Budget> budgets,
                                                 List<FinancialGoal> goals,
                                                 List<Transaction> transactions);
}
