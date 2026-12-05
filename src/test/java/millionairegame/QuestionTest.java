package millionairegame;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuestionTest {

    private String[] validChoices() {
        return new String[]{"First", "Second", "Third", "Fourth"};
    }

    @Test
    void testValidQuestionAndIsCorrect() {
        Question q = new Question("What is 1 + 1?", validChoices(), 2);

        assertEquals("What is 1 + 1?", q.getQuestionText());
        assertArrayEquals(validChoices(), q.getChoices());
        assertEquals(2, q.getCorrectAnsIndex());
        assertEquals("Third", q.getCorrectAns());

        // Only index 2 should return true
        assertTrue(q.isCorrect(2));
        assertFalse(q.isCorrect(0));
        assertFalse(q.isCorrect(1));
        assertFalse(q.isCorrect(3));

        // Boundary indices (0 and 3) are allowed
        assertDoesNotThrow(() -> new Question("Question?", validChoices(), 0));
        assertDoesNotThrow(() -> new Question("Question?", validChoices(), 3));
    }

    @Test
    void testInvalidQuestionTextAndIndex() {
        // Null or blank question text
        assertThrows(IllegalArgumentException.class, () -> new Question(null, validChoices(), 0));
        assertThrows(IllegalArgumentException.class, () -> new Question("", validChoices(), 0));
        assertThrows(IllegalArgumentException.class, () -> new Question("   ", validChoices(), 0));

        // Correct index out of range (must be 0 to 3)
        assertThrows(IllegalArgumentException.class, () -> new Question("Question?", validChoices(), -1));
        assertThrows(IllegalArgumentException.class, () -> new Question("Question?", validChoices(), 4));
    }

    @Test
    void testInvalidChoices() {
        // Null or wrong number of choices
        assertThrows(IllegalArgumentException.class, () -> new Question("Question?", null, 0));
        assertThrows(IllegalArgumentException.class, () -> new Question("Question?", new String[]{"A", "B", "C"}, 0));
        assertThrows(IllegalArgumentException.class, () -> new Question("Question?", new String[]{"A", "B", "C", "D", "E"}, 0));

        // Null or blank individual choice
        assertThrows(IllegalArgumentException.class, () -> new Question("Question?", new String[]{"A", null, "C", "D"}, 0));
        assertThrows(IllegalArgumentException.class, () -> new Question("Question?", new String[]{"A", "B", "   ", "D"}, 0));
    }

    @Test
    void testChoicesAreCopiedSafely() {
        String[] original = validChoices();
        Question q = new Question("Question?", original, 0);

        // Modifying the input array or the returned array must not alter the Question
        original[0] = "Hacked";
        q.getChoices()[0] = "Hacked";

        assertEquals("First", q.getChoices()[0]);
        assertEquals("First", q.getCorrectAns());
    }
}