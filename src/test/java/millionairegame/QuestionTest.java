package millionairegame;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuestionTest {

    // Helper returning a fresh 4-element array so tests don't accidentally share mutated state
    private String[] validChoices() {
        return new String[]{"First", "Second", "Third", "Fourth"};
    }

    @Test
    void testValidQuestionAndIsCorrect() {
        Question q = new Question("What is 1 + 1?", validChoices(), 2);

        assertEquals("What is 1 + 1?", q.getQuestionText()); // stores and returns exact question prompt
        assertArrayEquals(validChoices(), q.getChoices()); // stores and returns all 4 choices in order
        assertEquals(2, q.getCorrectAnsIndex()); // stores and returns zero-based correct index (2 = C)
        assertEquals("Third", q.getCorrectAns()); // maps index 2 to the 3rd choice string ("Third")

        // Only index 2 should evaluate to true; all other indices (including out-of-range) return false
        assertTrue(q.isCorrect(2)); // matches correctAnsIndex
        assertFalse(q.isCorrect(0)); // wrong choice A
        assertFalse(q.isCorrect(1)); // wrong choice B
        assertFalse(q.isCorrect(3)); // wrong choice D
        assertFalse(q.isCorrect(-1)); // out-of-range negative index safely returns false
        assertFalse(q.isCorrect(4)); // out-of-range index >= 4 safely returns false

        // Boundary indices 0 (first choice A) and 3 (last choice D) must be accepted
        assertDoesNotThrow(() -> new Question("Question?", validChoices(), 0));
        assertDoesNotThrow(() -> new Question("Question?", validChoices(), 3));
    }

    @Test
    void testInvalidQuestionTextAndIndex() {
        // assertAll runs every check so all failures are reported together
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Question(null, validChoices(), 0)), // rejects null prompt
                () -> assertThrows(IllegalArgumentException.class, () -> new Question("", validChoices(), 0)), // rejects empty prompt
                () -> assertThrows(IllegalArgumentException.class, () -> new Question("   ", validChoices(), 0)), // rejects whitespace-only prompt
                () -> assertThrows(IllegalArgumentException.class, () -> new Question("Question?", validChoices(), -1)), // rejects index below 0
                () -> assertThrows(IllegalArgumentException.class, () -> new Question("Question?", validChoices(), 4)) // rejects index above 3
        );
    }

    @Test
    void testInvalidChoices() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Question("Question?", null, 0)), // rejects null choices array
                () -> assertThrows(IllegalArgumentException.class, () -> new Question("Question?", new String[]{"A", "B", "C"}, 0)), // rejects fewer than 4 choices
                () -> assertThrows(IllegalArgumentException.class, () -> new Question("Question?", new String[]{"A", "B", "C", "D", "E"}, 0)), // rejects more than 4 choices
                () -> assertThrows(IllegalArgumentException.class, () -> new Question("Question?", new String[]{"A", null, "C", "D"}, 0)), // rejects null choice element
                () -> assertThrows(IllegalArgumentException.class, () -> new Question("Question?", new String[]{"A", "B", "", "D"}, 0)), // rejects empty choice element
                () -> assertThrows(IllegalArgumentException.class, () -> new Question("Question?", new String[]{"A", "B", "   ", "D"}, 0)) // rejects whitespace-only choice element
        );
    }

    @Test
    void testChoicesAreCopiedSafely() {
        String[] original = validChoices();
        Question q = new Question("Question?", original, 0);

        // Mutating either the caller's original array or the array returned by getChoices()
        original[0] = "Hacked";
        q.getChoices()[0] = "Hacked";

        assertEquals("First", q.getChoices()[0]); // internal array remains untouched because constructor cloned it
        assertEquals("First", q.getCorrectAns()); // correct answer lookup still returns the original string
    }
}