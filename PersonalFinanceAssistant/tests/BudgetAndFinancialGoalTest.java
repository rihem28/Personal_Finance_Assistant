
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/** Runnable checks without requiring JUnit; later convert to JUnit tests. */
public class BudgetAndFinancialGoalTest {
    private static BigDecimal money(String n) { return new BigDecimal(n); }
    private static void check(boolean result, String label) {
        if (!result) throw new AssertionError(label);
        System.out.println("PASS: " + label);
    }
    private static void equalMoney(BigDecimal expected, BigDecimal actual, String label) {
        check(expected.compareTo(actual) == 0, label);
    }
    private static void reject(Runnable action, String label) {
        try { action.run(); throw new AssertionError("Expected rejection: " + label); }
        catch (IllegalArgumentException expected) { System.out.println("PASS: " + label); }
    }

    public static void main(String[] args) {
        YearMonth november = YearMonth.of(2026, 11);
        Budget food = new Budget(Category.FOOD, november, money("300.00"));
        equalMoney(money("60.00"), food.getRemaining(money("240")), "Remaining budget");
        equalMoney(money("80"), food.getUsagePercentage(money("240")), "Usage percentage");
        check(!food.isExceeded(money("300")), "Exactly at limit is not exceeded");
        check(food.isExceeded(money("340")), "Over budget detection");
        equalMoney(money("-40"), food.getRemaining(money("340")), "Negative remaining when exceeded");
        reject(() -> new Budget(Category.FOOD, november, money("0")), "Reject zero budget limit");
        reject(() -> food.getRemaining(money("-5")), "Reject negative spending");

        BudgetManager manager = new BudgetManager();
        manager.addBudget(food);
        check(manager.findBudget(Category.FOOD, november) == food, "Find budget");
        reject(() -> manager.addBudget(new Budget(Category.FOOD, november, money("100"))), "Reject duplicate");
        List<Transaction> transactions = List.of(
            new ExpenseTransaction(1, money("30"), LocalDate.of(2026, 11, 2), "Test transaction", Category.FOOD),
            new ExpenseTransaction(1, money("80"), LocalDate.of(2026, 11, 7), "Test transaction", Category.FOOD),
            new ExpenseTransaction(1, money("15"), LocalDate.of(2026, 11, 3), "Test transaction", Category.TRANSPORT),
            new ExpenseTransaction(1, money("40"), LocalDate.of(2026, 10, 10), "Test transaction", Category.FOOD),
            new IncomeTransaction(1, money("1000"), LocalDate.of(2026, 11, 5), "Test transaction", Category.FOOD));
        equalMoney(money("110"), manager.getTotalSpent(Category.FOOD, november, transactions), "Filter expense by category and month");
        equalMoney(BigDecimal.ZERO, manager.getTotalSpent(Category.FOOD, november, List.of()), "Empty transactions");
        check(manager.removeBudget(Category.FOOD, november), "Remove budget");

        FinancialGoal goal = new FinancialGoal("Laptop", money("600"), money("150"));
        equalMoney(money("25"), goal.getProgressPercentage(), "Goal progress");
        goal.addSavings(money("450"));
        check(goal.isAchieved(), "Goal achieved");
        equalMoney(BigDecimal.ZERO, goal.getRemainingAmount(), "Goal remaining zero");
        reject(() -> goal.addSavings(money("-1")), "Reject negative savings");
        System.out.println("All budget and financial goal checks passed.");
    }
}
