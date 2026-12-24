import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GoalBasedRecommendationStrategyTest extends TestData {

    private GoalBasedRecommendationStrategy strategy;
    private List<Budget> noBudgets;

    @BeforeEach
    void setUp() {
        strategy = new GoalBasedRecommendationStrategy();
        noBudgets = new ArrayList<>();
    }

    /** November transactions: one salary on the 1st and the given expenses. */
    private List<Transaction> november(String salary, String... expenses) {
        List<Transaction> list = new ArrayList<>();
        list.add(income(salary, 11, 1, Category.SALARY));
        for (String amount : expenses) {
            list.add(expense(amount, 11, 10, Category.OTHER));
        }
        return list;
    }

    private FinancialGoal goal(String name, String target, String saved) {
        return new FinancialGoal(name, money(target), money(saved));
    }

    private List<Recommendation> run(List<Transaction> transactions, FinancialGoal... goals) {
        return strategy.generateRecommendations(noBudgets, Arrays.asList(goals), transactions);
    }

    @Test
    void positiveSurplusGivesMonthsNeeded() {
        // surplus = 2000 - (700 + 325 + 685) = 290 ; remaining = 1200 ; 1200 / 290 = 4.14 -> 5 months
        List<Recommendation> result = run(
                november("2000.00", "700.00", "325.00", "685.00"),
                goal("Laptop", "1500.00", "300.00"));

        assertEquals(1, result.size());
        Recommendation r = result.get(0);
        assertEquals(Priority.LOW, r.getPriority());
        assertNull(r.getCategory());
        assertTrue(r.getMessage().contains("290.00"));
        assertTrue(r.getMessage().contains("'Laptop'"));
        assertTrue(r.getMessage().contains("1200.00 remaining"));
        assertTrue(r.getMessage().contains("5 more month(s)"));
    }

    @Test
    void monthsNeededAreRoundedUp() {
        // surplus 300, remaining 1000 -> 3.33 -> 4 months
        List<Recommendation> result = run(november("1000.00", "700.00"), goal("Trip", "1000.00", "0.00"));

        assertTrue(result.get(0).getMessage().contains("4 more month(s)"));
    }

    @Test
    void exactDivisionIsNotRoundedUp() {
        // surplus 250, remaining 1000 -> exactly 4 months
        List<Recommendation> result = run(november("1000.00", "750.00"), goal("Trip", "1000.00", "0.00"));

        assertTrue(result.get(0).getMessage().contains("4 more month(s)"));
    }

    @Test
    void goalTakingMoreThanTwelveMonthsIsMedium() {
        // surplus 100, remaining 1500 -> 15 months
        List<Recommendation> result = run(november("1000.00", "900.00"), goal("Car", "1500.00", "0.00"));

        assertEquals(Priority.MEDIUM, result.get(0).getPriority());
    }

    @Test
    void goalTakingExactlyTwelveMonthsIsLow() {
        // surplus 100, remaining 1200 -> 12 months (boundary)
        List<Recommendation> result = run(november("1000.00", "900.00"), goal("Car", "1200.00", "0.00"));

        assertEquals(Priority.LOW, result.get(0).getPriority());
    }

    @Test
    void negativeSurplusGivesHighRecommendation() {
        List<Recommendation> result = run(november("500.00", "800.00"), goal("Laptop", "1500.00", "300.00"));

        assertEquals(1, result.size());
        Recommendation r = result.get(0);
        assertEquals(Priority.HIGH, r.getPriority());
        assertTrue(r.getMessage().contains("-300.00"));
        assertTrue(r.getMessage().contains("Reduce your spending"));
    }

    @Test
    void zeroSurplusGivesHighRecommendation() {
        List<Recommendation> result = run(november("500.00", "500.00"), goal("Laptop", "1500.00", "300.00"));

        assertEquals(Priority.HIGH, result.get(0).getPriority());
    }

    @Test
    void achievedGoalsAreIgnored() {
        List<Recommendation> result = run(november("2000.00", "500.00"), goal("Done", "500.00", "500.00"));

        assertTrue(result.isEmpty());
    }

    @Test
    void noGoalsGivesNoRecommendation() {
        assertTrue(run(november("2000.00", "500.00")).isEmpty());
    }

    @Test
    void noTransactionsGivesNoRecommendation() {
        List<Recommendation> result = run(new ArrayList<Transaction>(), goal("Laptop", "1500.00", "0.00"));

        assertTrue(result.isEmpty());
    }

    @Test
    void onlyTheMostRecentMonthIsUsed() {
        List<Transaction> transactions = new ArrayList<>();
        transactions.add(income("5000.00", 10, 1, Category.SALARY)); // October, must be ignored
        transactions.add(income("1000.00", 11, 1, Category.SALARY));
        transactions.add(expense("900.00", 11, 5, Category.OTHER));

        List<Recommendation> result = run(transactions, goal("Laptop", "1000.00", "0.00"));

        assertTrue(result.get(0).getMessage().contains("100.00"));
        assertTrue(result.get(0).getMessage().contains("10 more month(s)"));
    }

    @Test
    void eachUnachievedGoalGetsItsOwnRecommendation() {
        List<Recommendation> result = run(november("2000.00", "1000.00"),
                goal("Laptop", "1500.00", "300.00"),
                goal("Done", "100.00", "100.00"),
                goal("Trip", "800.00", "0.00"));

        assertEquals(2, result.size());
        assertTrue(result.get(0).getMessage().contains("'Laptop'"));
        assertTrue(result.get(1).getMessage().contains("'Trip'"));
    }
}
