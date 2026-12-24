import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SavingsAdvisorTest {

    private static Recommendation rec(String message, Priority priority) {
        return new Recommendation(message, null, priority);
    }

    private static List<Budget> budgets() {
        return new ArrayList<>();
    }

    private static List<FinancialGoal> goals() {
        return new ArrayList<>();
    }

    private static List<Transaction> transactions() {
        return new ArrayList<>();
    }

    @Test
    void recommendationsAreSortedByPriority() {
        RecommendationStrategy strategy = (b, g, t) -> {
            List<Recommendation> list = new ArrayList<>();
            list.add(rec("low", Priority.LOW));
            list.add(rec("high-1", Priority.HIGH));
            list.add(rec("medium", Priority.MEDIUM));
            list.add(rec("high-2", Priority.HIGH));
            return list;
        };
        SavingsAdvisor advisor = new SavingsAdvisor(strategy);

        List<Recommendation> result = advisor.generateRecommendations(budgets(), goals(), transactions());

        assertEquals(4, result.size());
        assertEquals("high-1", result.get(0).getMessage()); // equal priorities keep their order
        assertEquals("high-2", result.get(1).getMessage());
        assertEquals("medium", result.get(2).getMessage());
        assertEquals("low", result.get(3).getMessage());
    }


    @Test
    void worksWhenTheStrategyReturnsAnImmutableList() {
        RecommendationStrategy strategy = (b, g, t) ->
                List.of(rec("low", Priority.LOW), rec("high", Priority.HIGH));
        SavingsAdvisor advisor = new SavingsAdvisor(strategy);

        List<Recommendation> result = advisor.generateRecommendations(budgets(), goals(), transactions());

        assertEquals("high", result.get(0).getMessage());
        assertEquals("low", result.get(1).getMessage());
    }

    @Test
    void emptyStrategyResultGivesEmptyList() {
        SavingsAdvisor advisor = new SavingsAdvisor((b, g, t) -> new ArrayList<Recommendation>());

        assertTrue(advisor.generateRecommendations(budgets(), goals(), transactions()).isEmpty());
    }

    @Test
    void inputsArePassedToTheStrategy() {
        Object[] seen = new Object[3];
        RecommendationStrategy strategy = (b, g, t) -> {
            seen[0] = b;
            seen[1] = g;
            seen[2] = t;
            return new ArrayList<Recommendation>();
        };
        SavingsAdvisor advisor = new SavingsAdvisor(strategy);
        List<Budget> budgets = budgets();
        List<FinancialGoal> goals = goals();
        List<Transaction> transactions = transactions();

        advisor.generateRecommendations(budgets, goals, transactions);

        assertSame(budgets, seen[0]);
        assertSame(goals, seen[1]);
        assertSame(transactions, seen[2]);
    }

    @Test
    void strategyCanBeReplacedAtRuntime() {
        RecommendationStrategy first = (b, g, t) -> List.of(rec("first", Priority.LOW));
        RecommendationStrategy second = (b, g, t) -> List.of(rec("second", Priority.LOW));
        SavingsAdvisor advisor = new SavingsAdvisor(first);

        assertSame(first, advisor.getRecommendationStrategy());
        assertEquals("first",
                advisor.generateRecommendations(budgets(), goals(), transactions()).get(0).getMessage());

        advisor.setRecommendationStrategy(second);

        assertSame(second, advisor.getRecommendationStrategy());
        assertEquals("second",
                advisor.generateRecommendations(budgets(), goals(), transactions()).get(0).getMessage());
    }

    @Test
    void nullStrategyIsRejected() {
        assertThrows(NullPointerException.class, () -> new SavingsAdvisor(null));

        SavingsAdvisor advisor = new SavingsAdvisor((b, g, t) -> new ArrayList<Recommendation>());
        assertThrows(NullPointerException.class, () -> advisor.setRecommendationStrategy(null));
    }

    @Test
    void nullInputListsAreRejected() {
        SavingsAdvisor advisor = new SavingsAdvisor((b, g, t) -> new ArrayList<Recommendation>());

        assertThrows(NullPointerException.class,
                () -> advisor.generateRecommendations(null, goals(), transactions()));
        assertThrows(NullPointerException.class,
                () -> advisor.generateRecommendations(budgets(), null, transactions()));
        assertThrows(NullPointerException.class,
                () -> advisor.generateRecommendations(budgets(), goals(), null));
    }
}
