
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Tracks recorded progress toward a savings target; does not transfer account money. */
public class FinancialGoal {
    private final String goalName;
    private final BigDecimal targetAmount;
    private BigDecimal savedAmount;

    public FinancialGoal(String goalName, BigDecimal targetAmount, BigDecimal savedAmount) {
        if (goalName == null || goalName.isBlank()) {
            throw new IllegalArgumentException("Goal name is required");
        }
        if (targetAmount == null || targetAmount.signum() <= 0) {
            throw new IllegalArgumentException("Target must be positive");
        }
        if (savedAmount == null || savedAmount.signum() < 0) {
            throw new IllegalArgumentException("Saved amount must be non-negative");
        }
        this.goalName = goalName;
        this.targetAmount = targetAmount;
        this.savedAmount = savedAmount;
    }

    public String getGoalName() { return goalName; }
    public BigDecimal getTargetAmount() { return targetAmount; }
    public BigDecimal getSavedAmount() { return savedAmount; }

    public void addSavings(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Savings added must be positive");
        }
        savedAmount = savedAmount.add(amount);
    }

    public BigDecimal getProgressPercentage() {
        return savedAmount.multiply(BigDecimal.valueOf(100))
                          .divide(targetAmount, 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getRemainingAmount() {
        return targetAmount.subtract(savedAmount).max(BigDecimal.ZERO);
    }

    public boolean isAchieved() {
        return savedAmount.compareTo(targetAmount) >= 0;
    }
}
