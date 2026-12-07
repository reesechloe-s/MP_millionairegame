package millionairegame;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuestionBankTest {

    // Helper to build a valid Question quickly for validation tests
    private Question makeQuestion(String text) {
        return new Question(text, new String[]{"A", "B", "C", "D"}, 0);
    }

    @Test
    void testLoadSizesAndImmutability() throws InvalidQuestionException {
        List<Question> mainQuestions = QuestionBank.loadQuestions();
        List<Question> backupQuestions = QuestionBank.loadBackupQuestions();

        assertEquals(15, mainQuestions.size()); // main bank must load all 15 tiers (Q1-Q15)
        assertEquals(3, backupQuestions.size()); // backup bank must load 3 questions (easy, medium, hard)

        // Both returned lists must be unmodifiable so callers cannot corrupt the question bank
        assertThrows(UnsupportedOperationException.class, () -> mainQuestions.add(makeQuestion("Extra?")));
        assertThrows(UnsupportedOperationException.class, () -> backupQuestions.add(makeQuestion("Extra?")));
    }

    @Test
    void testLoadedQuestionsAreValidAndUnique() throws InvalidQuestionException {
        // Combine all 18 questions to ensure no backup question repeats a main question
        List<Question> all = new ArrayList<>(QuestionBank.loadQuestions());
        all.addAll(QuestionBank.loadBackupQuestions());

        List<String> seenTexts = new ArrayList<>();

        for (Question q : all) {
            assertNotNull(q); // no slot in either bank may be null

            // Check that no earlier question in the combined list has the same normalized prompt
            String normalizedText = q.getQuestionText().trim().toLowerCase();
            assertFalse(seenTexts.contains(normalizedText),
                    "Duplicate question: " + q.getQuestionText()); // fails if prompt was already seen
            seenTexts.add(normalizedText);

            // Compare every pair of choices to ensure all 4 options are distinct
            String[] choices = q.getChoices();
            assertEquals(4, choices.length); // must have exactly 4 answer options
            for (int i = 0; i < choices.length; i++) {
                for (int j = i + 1; j < choices.length; j++) {
                    assertNotEquals(choices[i].trim(), choices[j].trim(),
                            "Duplicate choice in question: " + q.getQuestionText()); // no two options may match
                }
            }

            assertTrue(q.getCorrectAnsIndex() >= 0 && q.getCorrectAnsIndex() <= 3); // answer index must map to A-D (0-3)
        }
    }

    @Test
    void testValidateAcceptsValidList() {
        List<Question> list = List.of(makeQuestion("Q1?"), makeQuestion("Q2?"), makeQuestion("Q3?"));

        // Passing a list of 3 distinct, non-null questions with expectedSize=3 must succeed without throwing
        assertDoesNotThrow(() -> QuestionBank.validateQuestions(list, 3));
    }

    @Test
    void testValidateRejectsInvalidLists() {
        List<Question> twoQuestions = List.of(makeQuestion("Q1?"), makeQuestion("Q2?"));

        // assertAll runs every check so all failures are reported together
        assertAll(
                () -> assertThrows(InvalidQuestionException.class, () -> QuestionBank.validateQuestions(twoQuestions, 3)), // rejects list shorter than expectedSize
                () -> assertThrows(InvalidQuestionException.class, () -> QuestionBank.validateQuestions(null, 3)), // rejects null list
                () -> assertThrows(InvalidQuestionException.class, () -> QuestionBank.validateQuestions(List.of(), 3)), // rejects empty list
                () -> assertThrows(IllegalArgumentException.class, () -> QuestionBank.validateQuestions(twoQuestions, 0)), // rejects zero expectedSize
                () -> assertThrows(IllegalArgumentException.class, () -> QuestionBank.validateQuestions(twoQuestions, -1)) // rejects negative expectedSize
        );
    }

    @Test
    void testValidateRejectsNullItemOrDuplicates() {
        List<Question> withNull = new ArrayList<>();
        withNull.add(makeQuestion("Q1?"));
        withNull.add(null);

        List<Question> withDuplicate = List.of(
                makeQuestion("Same question?"),
                makeQuestion("  SAME QUESTION?  ") // same text after trim() and case-folding
        );

        assertThrows(InvalidQuestionException.class, () -> QuestionBank.validateQuestions(withNull, 2)); // rejects list containing a null element
        assertThrows(InvalidQuestionException.class, () -> QuestionBank.validateQuestions(withDuplicate, 2)); // rejects case-insensitive/whitespace-padded duplicate prompts
    }
}