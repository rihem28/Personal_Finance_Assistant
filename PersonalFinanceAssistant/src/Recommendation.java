import java.util.Objects;

/**
 * A single savings suggestion produced by a {@link RecommendationStrategy}.
 * Immutable. The category may be null when the suggestion is not tied to one
 * category (for example a goal-related suggestion).
 */
public class Recommendation {


    private final String message;
    private final Category category;
    private final Priority priority;

    public Recommendation(String message, Category category, Priority priority) {
        this.message = Objects.requireNonNull(message, "message must not be null");
        this.category = category;
        this.priority = Objects.requireNonNull(priority, "priority must not be null");
    }

    public String getMessage() {
        return message;
    }

    public Category getCategory() {
        return category;
    }

    public Priority getPriority() {
        return priority;
    }

    @Override
    public String toString() {
        String cat = (category != null) ? category + " - " : "";
        return "[" + priority + "] " + cat + message;
    }
}
