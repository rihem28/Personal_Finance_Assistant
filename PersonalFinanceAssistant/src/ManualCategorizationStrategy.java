/** Uses the category the user chose when creating the transaction. */
public class ManualCategorizationStrategy implements TransactionCategorizationStrategy {
    @Override
    public Category categorize(Transaction transaction) {
        return transaction.getCategory();
    }
}
