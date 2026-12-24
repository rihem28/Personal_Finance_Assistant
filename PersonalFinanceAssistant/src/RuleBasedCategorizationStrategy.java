/** Picks a category from keywords found in the description. */
public class RuleBasedCategorizationStrategy implements TransactionCategorizationStrategy {
    @Override
    public Category categorize(Transaction transaction) {
        String d = transaction.getDescription().toLowerCase();
        if (d.contains("salary") || d.contains("payroll") || d.contains("wage")) return Category.SALARY;
        if (d.contains("restaurant") || d.contains("grocer") || d.contains("cafe")
                || d.contains("pizza") || d.contains("food")) return Category.FOOD;
        if (d.contains("bus") || d.contains("taxi") || d.contains("fuel")
                || d.contains("metro") || d.contains("train")) return Category.TRANSPORT;
        if (d.contains("shop") || d.contains("store") || d.contains("clothes")
                || d.contains("amazon")) return Category.SHOPPING;
        return Category.OTHER;
    }
}
