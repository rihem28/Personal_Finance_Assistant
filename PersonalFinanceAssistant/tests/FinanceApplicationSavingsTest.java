import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests: the whole chain from transactions and budgets to
 * recommendations and alerts, through FinanceApplication.
 */
class FinanceApplicationSavingsTest extends TestData {

    private FinanceApplication app;

    @BeforeEach
    void setUp() {
        app = new FinanceApplication();
    }

    private void addFoodExpense(String amount, int day) {
        app.addExpense(money(amount), LocalDate.of(2026, 11, day), "Restaurant", Category.FOOD);
    }

    @Test
    void diningBudgetExceededProducesAnExplainedHighRecommendation() {
        app.addBudget(Category.FOOD, NOV, money("300.00"));
        addFoodExpense("120.00", 3);
        addFoodExpense("95.00", 9);
        addFoodExpense("110.00", 16);

        List<Recommendation> result = app.getRecommendations();

        assertEquals(1, result.size());
        Recommendation r = result.get(0);
        assertEquals(Priority.HIGH, r.getPriority());
        assertEquals(Category.FOOD, r.getCategory());
        assertTrue(r.getMessage().contains("over by 25.00"));
        assertTrue(r.getMessage().contains("Review your FOOD expenses"));
    }

    @Test
    void spendingWithinBudgetProducesNoRecommendation() {
        app.addBudget(Category.FOOD, NOV, money("300.00"));
        addFoodExpense("100.00", 3);

        assertTrue(app.getRecommendations().isEmpty());
    }

    @Test
    void budgetCloseToItsLimitProducesAWarning() {
        app.addBudget(Category.TRANSPORT, NOV, money("100.00"));
        app.addExpense(money("85.00"), LocalDate.of(2026, 11, 4), "Taxi", Category.TRANSPORT);

        List<Recommendation> result = app.getRecommendations();

        assertEquals(1, result.size());
        assertEquals(Priority.MEDIUM, result.get(0).getPriority());
    }

    @Test
    void unusuallyLargeExpenseProducesAnAlert() {
        app.addExpense(money("650.00"), LocalDate.of(2026, 11, 18), "New phone", Category.SHOPPING);

        assertFalse(app.getAlerts().isEmpty());
    }

    @Test
    void smallExpensesProduceNoAlert() {
        addFoodExpense("20.00", 3);

        assertTrue(app.getAlerts().isEmpty());
    }

    @Test
    void emptyApplicationProducesNothing() {
        assertTrue(app.getRecommendations().isEmpty());
        assertTrue(app.getAlerts().isEmpty());
    }
}
