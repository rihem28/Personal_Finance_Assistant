import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SpendingAnalyzerTest {
    private Transaction expense(String amount, Category category) {
        return new ExpenseTransaction(1, new BigDecimal(amount), LocalDate.of(2026, 11, 4), "Purchase", category);
    }
    @Test void sumsOnlyExpenses() {
        SpendingAnalyzer a = new SpendingAnalyzer(new ThresholdAnalysis(new BigDecimal("500")));
        List<Transaction> tx = List.of(expense("20.50", Category.FOOD), expense("30", Category.SHOPPING),
                new IncomeTransaction(2, new BigDecimal("1000"), LocalDate.of(2026, 11, 3), "Salary", Category.SALARY));
        assertEquals(0, new BigDecimal("50.50").compareTo(a.totalExpenses(tx)));
        assertEquals(0, new BigDecimal("20.50").compareTo(a.totalByCategory(tx, Category.FOOD)));
        assertEquals(0, new BigDecimal("50.50").compareTo(a.totalByMonth(tx, YearMonth.of(2026, 11))));
    }
    @Test void thresholdFlagsOnlyLargeExpenses() {
        SpendingAnalyzer a = new SpendingAnalyzer(new ThresholdAnalysis(new BigDecimal("500")));
        assertEquals(1, a.analyzeTransactions(List.of(expense("650", Category.SHOPPING), expense("500", Category.FOOD))).size());
    }
    @Test void categoryThresholdCanReplaceStrategy() {
        SpendingAnalyzer a = new SpendingAnalyzer(new ThresholdAnalysis(new BigDecimal("500")));
        CategoryThresholdAnalysis category = new CategoryThresholdAnalysis();
        category.setThreshold(Category.FOOD, new BigDecimal("40"));
        a.setAnalysisStrategy(category);
        assertEquals(1, a.analyzeTransactions(List.of(expense("45", Category.FOOD), expense("700", Category.SHOPPING))).size());
    }
    @Test void budgetAlertsAndIncomeTotals() {
        SpendingAnalyzer a = new SpendingAnalyzer(new ThresholdAnalysis(new BigDecimal("500")));
        List<Transaction> tx = List.of(expense("325", Category.FOOD),
                new IncomeTransaction(2, new BigDecimal("1000"), LocalDate.of(2026, 11, 3), "Salary", Category.SALARY));
        List<SpendingAlert> alerts = a.analyzeBudgets(List.of(new Budget(Category.FOOD, YearMonth.of(2026, 11), new BigDecimal("300"))), tx);
        assertEquals(1, alerts.size());
        assertNull(alerts.get(0).getTransaction());
        assertEquals(0, new BigDecimal("1000").compareTo(a.totalIncome(tx)));
        assertTrue(a.analyzeTransactions(List.of(expense("650", Category.FOOD))).get(0).getMessage().contains("500 TND threshold"));
    }
}
