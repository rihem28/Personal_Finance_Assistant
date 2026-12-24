import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecommendationTest {

    @Test
    void gettersReturnConstructorValues() {
        Recommendation r = new Recommendation("Cut dining costs", Category.FOOD, Priority.HIGH);

        assertEquals("Cut dining costs", r.getMessage());
        assertEquals(Category.FOOD, r.getCategory());
        assertEquals(Priority.HIGH, r.getPriority());
    }

    @Test
    void priorityConstantsHaveExpectedValues() {
        assertEquals(0, Priority.HIGH.ordinal());
        assertEquals(1, Priority.MEDIUM.ordinal());
        assertEquals(2, Priority.LOW.ordinal());
    }

    @Test
    void categoryMayBeNull() {
        Recommendation r = new Recommendation("Save more", null, Priority.LOW);

        assertNull(r.getCategory());
    }

    @Test
    void nullMessageIsRejected() {
        assertThrows(NullPointerException.class,
                () -> new Recommendation(null, Category.FOOD, Priority.LOW));
    }

    @Test
    void nullPriorityIsRejected() {
        assertThrows(NullPointerException.class,
                () -> new Recommendation("msg", Category.FOOD, null));
    }

    @Test
    void toStringIncludesPriorityCategoryAndMessage() {
        Recommendation r = new Recommendation("Review expenses", Category.FOOD, Priority.HIGH);

        assertEquals("[HIGH] FOOD - Review expenses", r.toString());
    }

    @Test
    void toStringOmitsCategoryWhenNull() {
        Recommendation r = new Recommendation("Save more", null, Priority.LOW);

        assertEquals("[LOW] Save more", r.toString());
    }
}
