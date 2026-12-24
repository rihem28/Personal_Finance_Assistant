import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class AccountTest {
    private Account newAccount() { return new Account(1, "Test", new BigDecimal("100.00")); }

    @Test void incomeIncreasesBalance() {
        Account a = newAccount();
        a.addTransaction(new IncomeTransaction(1, new BigDecimal("50"), LocalDate.now(), "Pay", Category.SALARY));
        assertEquals(0, new BigDecimal("150.00").compareTo(a.getBalance()));
    }

    @Test void expenseDecreasesBalance() {
        Account a = newAccount();
        a.addTransaction(new ExpenseTransaction(1, new BigDecimal("30"), LocalDate.now(), "Food", Category.FOOD));
        assertEquals(0, new BigDecimal("70.00").compareTo(a.getBalance()));
    }

    @Test void multipleTransactions() {
        Account a = newAccount();
        a.addTransaction(new IncomeTransaction(1, new BigDecimal("200"), LocalDate.now(), "Pay", Category.SALARY));
        a.addTransaction(new ExpenseTransaction(2, new BigDecimal("50"), LocalDate.now(), "Shop", Category.SHOPPING));
        a.addTransaction(new ExpenseTransaction(3, new BigDecimal("25.50"), LocalDate.now(), "Bus", Category.TRANSPORT));
        assertEquals(0, new BigDecimal("224.50").compareTo(a.getBalance()));
        assertEquals(3, a.getTransactions().size());
    }

    @Test void rejectsInvalidAmounts() {
        assertThrows(IllegalArgumentException.class, () ->
            new IncomeTransaction(1, BigDecimal.ZERO, LocalDate.now(), "x", Category.OTHER));
        assertThrows(IllegalArgumentException.class, () ->
            new ExpenseTransaction(1, new BigDecimal("-1"), LocalDate.now(), "x", Category.OTHER));
        assertThrows(IllegalArgumentException.class, () ->
            new ExpenseTransaction(1, null, LocalDate.now(), "x", Category.OTHER));
    }

    @Test void rejectsInvalidDates() {
        assertThrows(IllegalArgumentException.class, () ->
            new IncomeTransaction(1, BigDecimal.TEN, null, "x", Category.OTHER));
        assertThrows(IllegalArgumentException.class, () ->
            new IncomeTransaction(1, BigDecimal.TEN, LocalDate.now().plusDays(1), "x", Category.OTHER));
    }

    @Test void emptyAccount() {
        Account a = new Account(2, "Empty", BigDecimal.ZERO);
        assertEquals(0, BigDecimal.ZERO.compareTo(a.getBalance()));
        assertTrue(a.getTransactions().isEmpty());
    }

    @Test void ruleBasedCategorization() {
        Transaction t = new ExpenseTransaction(1, BigDecimal.TEN, LocalDate.now(), "Pizza night", Category.OTHER);
        assertEquals(Category.FOOD, new RuleBasedCategorizationStrategy().categorize(t));
    }
}
