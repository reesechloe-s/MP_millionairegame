package millionairegame;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for Question: valid construction, input validation, answer checking, and immutability.
 */
class QuestionTest {

    private String[] validChoices() {
        return new String[]{"First", "Second", "Third", "Fourth"};
    }


    @Test
    void validQuestion_exposesItsData() {
        Question q = new Question("What is 1 + 1?", validChoices(), 2);

        assertEquals("What is 1 + 1?", q.getQuestionText());
        assertArrayEquals(validChoices(), q.getChoices());
        assertEquals(2, q.getCorrectAnsIndex());
        assertEquals("Third", q.getCorrectAns());
    }

    @Test
    void isCorrect_trueOnlyForTheCorrectIndex() {
        Question q = new Question("Question?", validChoices(), 1);

        assertTrue(q.isCorrect(1));
        assertFalse(q.isCorrect(0));
        assertFalse(q.isCorrect(2));
        assertFalse(q.isCorrect(3));
    }

    @Test
    void correctIndex_boundaries0And3AreAccepted() {
        assertDoesNotThrow(() -> { new Question("Question?", validChoices(), 0); });
        assertDoesNotThrow(() -> { new Question("Question?", validChoices(), 3); });
    }


    // -- questionText validation --
    @Test
    void nullQuestionText_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Question(null, validChoices(), 0));
    }

    @Test
    void blankQuestionText_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Question("", validChoices(), 0));
        assertThrows(IllegalArgumentException.class, () -> new Question("   ", validChoices(), 0));
    }

    // -- choices validation --

    @Test
    void nullChoicesArray_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Question("Question?", null, 0));
    }

    @Test
    void wrongNumberOfChoices_isRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Question("Question?", new String[]{"A", "B", "C"}, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new Question("Question?", new String[]{"A", "B", "C", "D", "E"}, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new Question("Question?", new String[0], 0));
    }

    @Test
    void nullOrBlankIndividualChoice_isRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Question("Question?", new String[]{"A", null, "C", "D"}, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new Question("Question?", new String[]{"A", "B", "", "D"}, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new Question("Question?", new String[]{"A", "B", "C", "   "}, 0));
    }

    // -- correct index validation --

    @Test
    void correctIndexOutOfRange_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Question("Question?", validChoices(), -1));
        assertThrows(IllegalArgumentException.class, () -> new Question("Question?", validChoices(), 4));
    }

    // -- immutability check --

    @Test
    void changingTheOriginalArray_doesNotChangeTheQuestion() {
        String[] original = validChoices();
        Question q = new Question("Question?", original, 0);

        original[0] = "Hacked";

        assertEquals("First", q.getChoices()[0]);
        assertEquals("First", q.getCorrectAns());
    }

    @Test
    void changingTheReturnedArray_doesNotChangeTheQuestion() {
        Question q = new Question("Question?", validChoices(), 0);

        q.getChoices()[0] = "Hacked";

        assertEquals("First", q.getChoices()[0]);
        assertEquals("First", q.getCorrectAns());
    }
}