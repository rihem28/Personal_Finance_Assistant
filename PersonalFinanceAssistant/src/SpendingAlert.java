import java.util.Objects;

/** An alert for an unusual transaction or an exceeded budget. */
public class SpendingAlert {
    private final Transaction transaction;
    private final String message;
    private final AlertSeverity severity;

    public SpendingAlert(Transaction transaction, String message, AlertSeverity severity) {
        this.transaction = transaction;
        this.message = Objects.requireNonNull(message, "message");
        this.severity = Objects.requireNonNull(severity, "severity");
    }
    public SpendingAlert(String message, AlertSeverity severity) { this(null, message, severity); }
    public Transaction getTransaction() { return transaction; }
    public String getMessage() { return message; }
    public AlertSeverity getSeverity() { return severity; }
    @Override public String toString() { return "[" + severity + "] " + message; }
}
