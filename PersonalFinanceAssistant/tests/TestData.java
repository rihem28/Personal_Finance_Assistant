import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/** Shared fixtures for the uploaded JUnit tests. */
abstract class TestData {
    protected static final YearMonth NOV = YearMonth.of(2026, 11);
    protected static BigDecimal money(String value) { return new BigDecimal(value); }
    protected static Transaction expense(String amount, int month, int day, Category category) {
        return new ExpenseTransaction(1, money(amount), LocalDate.of(2026, month, day), "Test expense", category);
    }
    protected static Transaction income(String amount, int month, int day, Category category) {
        return new IncomeTransaction(1, money(amount), LocalDate.of(2026, month, day), "Test income", category);
    }
}
