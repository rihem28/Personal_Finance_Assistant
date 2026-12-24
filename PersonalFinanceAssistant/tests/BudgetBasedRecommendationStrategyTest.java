import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BudgetBasedRecommendationStrategyTest extends TestData {

    private BudgetBasedRecommendationStrategy strategy;
    private List<FinancialGoal> noGoals;

    @BeforeEach
    void setUp() {
        strategy = new BudgetBasedRecommendationStrategy();
        noGoals = new ArrayList<>();
    }

    private List<Recommendation> run(Budget budget, Transaction... transactions) {
        return strategy.generateRecommendations(
                Arrays.asList(budget), noGoals, Arrays.asList(transactions));
    }

    @Test
    void exceededBudgetGivesHighRecommendation() {
        Budget food = new Budget(Category.FOOD, NOV, money("300.00"));

        List<Recommendation> result = run(food,
                expense("120.00", 11, 3, Category.FOOD),
                expense("95.00", 11, 9, Category.FOOD),
                expense("110.00", 11, 16, Category.FOOD));

        assertEquals(1, result.size());
        Recommendation r = result.get(0);
        assertEquals(Priority.HIGH, r.getPriority());
        assertEquals(Category.FOOD, r.getCategory());
        assertTrue(r.getMessage().contains("over by 25.00"));
        assertTrue(r.getMessage().contains("Review your FOOD expenses"));
    }

    @Test
    void spendingExactlyAtLimitIsNotExceeded() {
        Budget food = new Budget(Category.FOOD, NOV, money("300.00"));

        List<Recommendation> result = run(food, expense("300.00", 11, 5, Category.FOOD));

        assertEquals(1, result.size());
        assertEquals(Priority.MEDIUM, result.get(0).getPriority());
    }

    @Test
    void usageAboveWarningThresholdGivesMediumRecommendation() {
        Budget transport = new Budget(Category.TRANSPORT, NOV, money("100.00"));

        List<Recommendation> result = run(transport,
                expense("50.00", 11, 2, Category.TRANSPORT),
                expense("35.00", 11, 14, Category.TRANSPORT));

        assertEquals(1, result.size());
        Recommendation r = result.get(0);
        assertEquals(Priority.MEDIUM, r.getPriority());
        assertEquals(Category.TRANSPORT, r.getCategory());
        assertTrue(r.getMessage().contains("85.00%"));
        assertTrue(r.getMessage().contains("15.00"));
    }

    @Test
    void usageExactlyAtThresholdGivesMediumRecommendation() {
        Budget transport = new Budget(Category.TRANSPORT, NOV, money("100.00"));

        List<Recommendation> result = run(transport, expense("80.00", 11, 2, Category.TRANSPORT));

        assertEquals(1, result.size());
        assertEquals(Priority.MEDIUM, result.get(0).getPriority());
    }

    @Test
    void usageBelowThresholdGivesNoRecommendation() {
        Budget transport = new Budget(Category.TRANSPORT, NOV, money("100.00"));

        List<Recommendation> result = run(transport, expense("50.00", 11, 2, Category.TRANSPORT));

        assertTrue(result.isEmpty());
    }

    @Test
    void noSpendingGivesNoRecommendation() {
        Budget food = new Budget(Category.FOOD, NOV, money("300.00"));

        assertTrue(run(food).isEmpty());
    }

    @Test
    void customWarningThresholdIsRespected() {
        Budget transport = new Budget(Category.TRANSPORT, NOV, money("100.00"));
        Transaction half = expense("50.00", 11, 2, Category.TRANSPORT);

        assertTrue(run(transport, half).isEmpty()); // default threshold is 80%

        strategy = new BudgetBasedRecommendationStrategy(new BigDecimal("50"));
        List<Recommendation> result = run(transport, half);

        assertEquals(1, result.size());
        assertEquals(Priority.MEDIUM, result.get(0).getPriority());
    }

    @Test
    void incomeTransactionsAreNotCountedAsSpending() {
        Budget food = new Budget(Category.FOOD, NOV, money("100.00"));

        List<Recommendation> result = run(food, income("500.00", 11, 1, Category.FOOD));

        assertTrue(result.isEmpty());
    }

    @Test
    void otherCategoriesAreIgnored() {
        Budget food = new Budget(Category.FOOD, NOV, money("100.00"));

        List<Recommendation> result = run(food, expense("500.00", 11, 3, Category.TRANSPORT));

        assertTrue(result.isEmpty());
    }

    @Test
    void otherMonthsAreIgnored() {
        Budget food = new Budget(Category.FOOD, NOV, money("100.00"));

        List<Recommendation> result = run(food, expense("500.00", 10, 28, Category.FOOD));

        assertTrue(result.isEmpty());
    }

    @Test
    void decimalAmountsAreCalculatedExactly() {
        // With double arithmetic 0.10 + 0.20 > 0.30, which would wrongly report an overspend.
        Budget food = new Budget(Category.FOOD, NOV, money("0.30"));

        List<Recommendation> result = run(food,
                expense("0.10", 11, 3, Category.FOOD),
                expense("0.20", 11, 4, Category.FOOD));

        assertEquals(1, result.size());
        assertEquals(Priority.MEDIUM, result.get(0).getPriority());
    }

    @Test
    void eachBudgetIsEvaluatedSeparately() {
        Budget food = new Budget(Category.FOOD, NOV, money("300.00"));
        Budget transport = new Budget(Category.TRANSPORT, NOV, money("100.00"));
        List<Budget> budgets = Arrays.asList(food, transport);
        List<Transaction> transactions = Arrays.asList(
                expense("325.00", 11, 3, Category.FOOD),
                expense("85.00", 11, 4, Category.TRANSPORT));

        List<Recommendation> result = strategy.generateRecommendations(budgets, noGoals, transactions);

        assertEquals(2, result.size());
        assertEquals(Priority.HIGH, result.get(0).getPriority());
        assertEquals(Category.FOOD, result.get(0).getCategory());
        assertEquals(Priority.MEDIUM, result.get(1).getPriority());
        assertEquals(Category.TRANSPORT, result.get(1).getCategory());
    }

    @Test
    void noBudgetsGivesNoRecommendation() {
        List<Recommendation> result = strategy.generateRecommendations(
                new ArrayList<Budget>(), noGoals,
                Arrays.asList(expense("500.00", 11, 3, Category.FOOD)));

        assertTrue(result.isEmpty());
    }

    @Test
    void invalidWarningThresholdIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new BudgetBasedRecommendationStrategy(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> new BudgetBasedRecommendationStrategy(new BigDecimal("-5")));
        assertThrows(IllegalArgumentException.class,
                () -> new BudgetBasedRecommendationStrategy(new BigDecimal("101")));
        assertThrows(IllegalArgumentException.class,
                () -> new BudgetBasedRecommendationStrategy(null));
    }
}
