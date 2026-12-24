import java.math.BigDecimal;
import java.time.LocalDate;

public class ExpenseTransaction extends Transaction {
    public ExpenseTransaction(int id, BigDecimal amount, LocalDate date,
                              String description, Category category) {
        super(id, amount, date, description, category);
    }

    @Override
    public BigDecimal getSignedAmount() {
        return getAmount().negate();
    }
}
