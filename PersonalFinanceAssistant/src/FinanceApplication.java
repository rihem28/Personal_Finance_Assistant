import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Integration layer: wires the modules together and offers a console menu.
 * Run with "--demo" to play the three demonstration scenarios.
 */
public class FinanceApplication {

    private static final BigDecimal UNUSUAL_THRESHOLD = new BigDecimal("500.00");

    private final Account account;
    private final BudgetManager budgetManager;
    private final SpendingAnalyzer spendingAnalyzer;
    private final SavingsAdvisor savingsAdvisor;
    private final List<FinancialGoal> goals = new ArrayList<>();
    private int nextTransactionId = 1;
    private Scanner scanner;
    private TransactionCategorizationStrategy categorizationStrategy = new RuleBasedCategorizationStrategy();

    public void setCategorizationStrategy(TransactionCategorizationStrategy strategy) {
        categorizationStrategy = java.util.Objects.requireNonNull(strategy);
    }

    public FinanceApplication() {
        this.account = new Account(1, "Main account", BigDecimal.ZERO);
        this.budgetManager = new BudgetManager();
        this.spendingAnalyzer = new SpendingAnalyzer(new ThresholdAnalysis(UNUSUAL_THRESHOLD));
        this.savingsAdvisor = new SavingsAdvisor(new BudgetBasedRecommendationStrategy());
    }

    // ------------------------------------------------------------------
    // Core operations (used by the menu and by the demo scenarios)
    // ------------------------------------------------------------------

    public void addIncome(BigDecimal amount, LocalDate date, String description, Category category) {
        account.addTransaction(
                FinanceOperations.transaction(true, nextTransactionId, amount, date, description, category, categorizationStrategy));
        nextTransactionId++;
    }

    public void addExpense(BigDecimal amount, LocalDate date, String description, Category category) {
        account.addTransaction(
                FinanceOperations.transaction(false, nextTransactionId, amount, date, description, category, categorizationStrategy));
        nextTransactionId++;
    }

    public void addBudget(Category category, YearMonth month, BigDecimal limit) {
        budgetManager.addBudget(new Budget(category, month, limit));
    }

    public void addGoal(String name, BigDecimal target, BigDecimal saved) {
        FinanceOperations.addGoal(goals, new FinancialGoal(name.trim(), target, saved));
    }

    public void addSavingsToGoal(String goalName, BigDecimal amount) {
        FinanceOperations.addSavings(goals, goalName.trim(), amount);
    }

    public List<Recommendation> getRecommendations() {
        return savingsAdvisor.generateRecommendations(
                budgetManager.getBudgets(), goals, account.getTransactions());
    }

    public List<SpendingAlert> getAlerts() {
        List<Transaction> ts = account.getTransactions();
        List<SpendingAlert> alerts = spendingAnalyzer.analyzeTransactions(ts);
        alerts.addAll(spendingAnalyzer.analyzeBudgets(budgetManager.getBudgets(), ts));
        return alerts;
    }

    // ------------------------------------------------------------------
    // Console menu
    // ------------------------------------------------------------------

    public void showMenu() {
        System.out.println("===== Personal Finance Assistant =====");
        System.out.println("1. Add income");
        System.out.println("2. Add expense");
        System.out.println("3. Add budget");
        System.out.println("4. Add savings goal");
        System.out.println("5. Show summary and budget usage");
        System.out.println("6. Show alerts");
        System.out.println("7. Show savings recommendations");
        System.out.println("8. Change recommendation strategy");
        System.out.println("9. Run demo scenarios");
        System.out.println("10. Add savings to goal");
        System.out.println("11. Change categorization strategy");
        System.out.println("0. Exit");
    }

    public void run() {
        scanner = new Scanner(System.in);
        boolean running = true;
        while (running) {
            showMenu();
            try {
                switch (readLine("Choice: ")) {
                    case "1": addTransactionFromInput(true); break;
                    case "2": addTransactionFromInput(false); break;
                    case "3": addBudgetFromInput(); break;
                    case "4": addGoalFromInput(); break;
                    case "5": showSummary(); break;
                    case "6": printAlerts(); break;
                    case "7": printRecommendations(); break;
                    case "8": changeStrategyFromInput(); break;
                    case "9": runDemoScenarios(); break;
                    case "10": addSavingsToGoal(readLine("Goal name: "), readAmount("Savings amount: ", false)); System.out.println("Savings added."); break;
                    case "11":
                        String mode = readLine("1. Automatic   2. Manual: ");
                        if (mode.equals("1")) setCategorizationStrategy(new RuleBasedCategorizationStrategy());
                        else if (mode.equals("2")) setCategorizationStrategy(new ManualCategorizationStrategy());
                        else throw new IllegalArgumentException("Unknown strategy");
                        break;
                    case "0": running = false; break;
                    default: System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException | DateTimeParseException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (NoSuchElementException e) {
                running = false; // input stream closed
            }
            System.out.println();
        }
        System.out.println("Goodbye.");
    }

    private void addTransactionFromInput(boolean income) {
        BigDecimal amount = readAmount("Amount: ", false);
        LocalDate date = LocalDate.parse(readLine("Date (yyyy-mm-dd): "));
        String description = readLine("Description: ");
        System.out.println("Categories: " + Arrays.toString(Category.values()));
        String input = readLine("Category (blank for active strategy): ");
        Category category = input.isEmpty() ? null : Category.valueOf(input.toUpperCase());
        if (income) {
            addIncome(amount, date, description, category);
        } else {
            addExpense(amount, date, description, category);
        }
        System.out.println("Transaction added.");
    }

    private void addBudgetFromInput() {
        Category category = readCategory();
        YearMonth month = YearMonth.parse(readLine("Month (yyyy-mm): "));
        BigDecimal limit = readAmount("Limit: ", false);
        addBudget(category, month, limit);
        System.out.println("Budget added.");
    }

    private void addGoalFromInput() {
        String name = readLine("Goal name: ");
        BigDecimal target = readAmount("Target amount: ", false);
        BigDecimal saved = readAmount("Already saved: ", true);
        addGoal(name, target, saved);
        System.out.println("Goal added.");
    }

    private void changeStrategyFromInput() {
        System.out.println("1. Budget-based   2. Goal-based");
        String choice = readLine("Strategy: ");
        if ("1".equals(choice)) {
            savingsAdvisor.setRecommendationStrategy(new BudgetBasedRecommendationStrategy());
        } else if ("2".equals(choice)) {
            savingsAdvisor.setRecommendationStrategy(new GoalBasedRecommendationStrategy());
        } else {
            System.out.println("Invalid choice.");
            return;
        }
        System.out.println("Active strategy: "
                + savingsAdvisor.getRecommendationStrategy().getClass().getSimpleName());
    }

    private void showSummary() {
        List<Transaction> transactions = account.getTransactions();
        System.out.println("Balance: " + account.getBalance());
        System.out.println("Total income: " + spendingAnalyzer.totalIncome(transactions));
        System.out.println("Total expenses: " + spendingAnalyzer.totalExpenses(transactions));
        for (Category c : Category.values()) {
            BigDecimal total = spendingAnalyzer.totalByCategory(transactions, c);
            if (total.signum() > 0) {
                System.out.println("  " + c + ": " + total);
            }
        }
        for (Budget b : budgetManager.getBudgets()) {
            BigDecimal spent = BudgetManager.getTotalSpent(b.getCategory(), b.getMonth(), transactions);
            System.out.println("Budget " + b.getCategory() + " " + b.getMonth() + ": "
                    + spent + " / " + b.getLimit()
                    + " (" + b.getUsagePercentage(spent) + "%)");
        }
    }

    private void printRecommendations() {
        System.out.println("-- Savings recommendations ("
                + savingsAdvisor.getRecommendationStrategy().getClass().getSimpleName() + ") --");
        List<Recommendation> recommendations = getRecommendations();
        if (recommendations.isEmpty()) {
            System.out.println("No recommendation.");
        }
        for (Recommendation r : recommendations) {
            System.out.println(r);
        }
    }

    private void printAlerts() {
        System.out.println("-- Alerts (unusual transactions and budgets) --");
        List<SpendingAlert> alerts = getAlerts();
        if (alerts.isEmpty()) {
            System.out.println("No alert.");
        }
        for (SpendingAlert a : alerts) {
            System.out.println("[" + a.getSeverity() + "] " + a.getMessage());
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private BigDecimal readAmount(String prompt, boolean allowZero) {
        BigDecimal value = new BigDecimal(readLine(prompt));
        if (value.signum() < 0 || (value.signum() == 0 && !allowZero)) {
            throw new IllegalArgumentException("amount must be " + (allowZero ? "non-negative" : "positive"));
        }
        return value;
    }

    private Category readCategory() {
        System.out.println("Categories: " + Arrays.toString(Category.values()));
        return Category.valueOf(readLine("Category: ").toUpperCase());
    }

    // ------------------------------------------------------------------
    // Demonstration scenarios
    // ------------------------------------------------------------------

    /** Scenario 1: the monthly FOOD budget is exceeded. */
    public void runBudgetExceededScenario() {
        addBudget(Category.FOOD, YearMonth.of(2026, 11), new BigDecimal("300.00"));
        addExpense(new BigDecimal("120.00"), LocalDate.of(2026, 11, 3), "Restaurant", Category.FOOD);
        addExpense(new BigDecimal("95.00"), LocalDate.of(2026, 11, 9), "Takeaway", Category.FOOD);
        addExpense(new BigDecimal("110.00"), LocalDate.of(2026, 11, 16), "Dinner with friends", Category.FOOD);

        System.out.println("=== Scenario 1 - Budget exceeded ===");
        showSummary();
        printRecommendations();
        printAlerts();
        System.out.println();
    }

    /** Scenario 2: TRANSPORT budget nearly used, plus an unusually large purchase. */
    public void runBudgetWarningScenario() {
        addBudget(Category.TRANSPORT, YearMonth.of(2026, 11), new BigDecimal("100.00"));
        addExpense(new BigDecimal("50.00"), LocalDate.of(2026, 11, 2), "Monthly bus pass", Category.TRANSPORT);
        addExpense(new BigDecimal("35.00"), LocalDate.of(2026, 11, 14), "Taxi", Category.TRANSPORT);
        addExpense(new BigDecimal("650.00"), LocalDate.of(2026, 11, 18), "New phone", Category.SHOPPING);

        System.out.println("=== Scenario 2 - Budget close to its limit and unusual transaction ===");
        showSummary();
        printRecommendations();
        printAlerts();
        System.out.println();
    }

    /** Scenario 3: savings goal, using the alternative goal-based strategy. */
    public void runGoalScenario() {
        savingsAdvisor.setRecommendationStrategy(new GoalBasedRecommendationStrategy());
        addIncome(new BigDecimal("2000.00"), LocalDate.of(2026, 11, 1), "Salary", Category.SALARY);
        addExpense(new BigDecimal("700.00"), LocalDate.of(2026, 11, 2), "Rent", Category.OTHER);
        addExpense(new BigDecimal("325.00"), LocalDate.of(2026, 11, 10), "Groceries and meals", Category.FOOD);
        addExpense(new BigDecimal("685.00"), LocalDate.of(2026, 11, 20), "Clothes and gadgets", Category.SHOPPING);
        addGoal("Laptop", new BigDecimal("1500.00"), new BigDecimal("300.00"));

        System.out.println("=== Scenario 3 - Savings goal (alternative strategy) ===");
        printRecommendations();
        printAlerts();
        System.out.println();
    }

    public static void runDemoScenarios() {
        new FinanceApplication().runBudgetExceededScenario();
        new FinanceApplication().runBudgetWarningScenario();
        new FinanceApplication().runGoalScenario();
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equals(args[0])) {
            runDemoScenarios();
        } else {
            new FinanceApplication().run();
        }
    }
}
