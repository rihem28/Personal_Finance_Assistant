/** A pluggable rule for identifying unusual expense transactions. */
public interface SpendingAnalysisStrategy {
    boolean isUnusual(Transaction transaction);
    String describe(Transaction transaction);
}
