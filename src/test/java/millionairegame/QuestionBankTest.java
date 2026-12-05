package millionairegame;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class QuestionBankTest {

    private Question makeQuestion(String text) {
        return new Question(text, new String[]{"A", "B", "C", "D"}, 0);
    }

    @Test
    void testLoadSizes() throws InvalidQuestionException {
        List<Question> mainQuestions = new ArrayList<>(QuestionBank.loadQuestions());
        List<Question> backupQuestions = QuestionBank.loadBackupQuestions();

        assertEquals(15, mainQuestions.size());
        assertEquals(3, backupQuestions.size());
    }

    @Test
    void testLoadedQuestionsAreValidAndUnique() throws InvalidQuestionException {
        List<Question> all = new ArrayList<>(QuestionBank.loadQuestions());
        all.addAll(QuestionBank.loadBackupQuestions());

        Set<String> seenTexts = new HashSet<>();

        for (Question q : all) {
            assertNotNull(q);

            // Question text must be unique across all 18 questions
            assertTrue(seenTexts.add(q.getQuestionText().trim().toLowerCase()),
                    "Duplicate question: " + q.getQuestionText());

            // Must have 4 unique choices and a valid correct answer index
            Set<String> choices = new HashSet<>(List.of(q.getChoices()));
            assertEquals(4, choices.size());
            assertTrue(q.getCorrectAnsIndex() >= 0 && q.getCorrectAnsIndex() <= 3);
        }
    }

    @Test
    void testValidateAcceptsValidList() {
        List<Question> list = List.of(makeQuestion("Q1?"), makeQuestion("Q2?"), makeQuestion("Q3?"));

        assertDoesNotThrow(() -> QuestionBank.validateQuestions(list, 3));
    }

    @Test
    void testValidateRejectsInvalidLists() {
        List<Question> twoQuestions = List.of(makeQuestion("Q1?"), makeQuestion("Q2?"));

        // Wrong size, null, or empty list
        assertThrows(InvalidQuestionException.class, () -> QuestionBank.validateQuestions(twoQuestions, 3));
        assertThrows(InvalidQuestionException.class, () -> QuestionBank.validateQuestions(null, 3));
        assertThrows(InvalidQuestionException.class, () -> QuestionBank.validateQuestions(List.of(), 3));

        // Invalid expectedSize argument
        assertThrows(IllegalArgumentException.class, () -> QuestionBank.validateQuestions(twoQuestions, 0));
    }

    @Test
    void testValidateRejectsNullItemOrDuplicates() {
        List<Question> withNull = new ArrayList<>();
        withNull.add(makeQuestion("Q1?"));
        withNull.add(null);

        List<Question> withDuplicate = List.of(
                makeQuestion("Same question?"),
                makeQuestion("  SAME QUESTION?  ")
        );

        assertThrows(InvalidQuestionException.class, () -> QuestionBank.validateQuestions(withNull, 2));
        assertThrows(InvalidQuestionException.class, () -> QuestionBank.validateQuestions(withDuplicate, 2));
    }
}