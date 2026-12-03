package millionairegame;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


class QuestionBankTest {

    // small helper to build a valid question with the given text
    private Question q(String text) {
        return new Question(text, new String[]{"A", "B", "C", "D"}, 0);
    }

    @Test
    void loadQuestions_returns15Questions() throws InvalidQuestionException {
        assertEquals(15, QuestionBank.loadQuestions().size());
    }

    @Test
    void loadBackupQuestions_returns3Questions() throws InvalidQuestionException {
        assertEquals(3, QuestionBank.loadBackupQuestions().size());
    }

    @Test
    void loadedQuestions_areNeverNull() throws InvalidQuestionException {
        for (Question question : QuestionBank.loadQuestions()) {
            assertNotNull(question);
        }
        for (Question question : QuestionBank.loadBackupQuestions()) {
            assertNotNull(question);
        }
    }

    @Test
    void loadedLists_areUnmodifiable() throws InvalidQuestionException {
        List<Question> questions = QuestionBank.loadQuestions();
        List<Question> backups = QuestionBank.loadBackupQuestions();

        assertThrows(UnsupportedOperationException.class, () -> questions.add(questions.get(0)));
        assertThrows(UnsupportedOperationException.class, () -> questions.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> backups.add(backups.get(0)));
        assertThrows(UnsupportedOperationException.class, () -> backups.remove(0));
    }

    @Test
    void everyQuestionAcrossBothLists_hasDifferentText() throws InvalidQuestionException {
        Set<String> seen = new HashSet<>();
        List<Question> all = new ArrayList<>(QuestionBank.loadQuestions());
        all.addAll(QuestionBank.loadBackupQuestions());

        for (Question question : all) {
            String text = question.getQuestionText().trim().toLowerCase();
            assertTrue(seen.add(text), "Duplicate question text: " + text);
        }
        assertEquals(18, seen.size());
    }

    @Test
    void everyQuestion_hasFourDifferentChoices() throws InvalidQuestionException {
        List<Question> all = new ArrayList<>(QuestionBank.loadQuestions());
        all.addAll(QuestionBank.loadBackupQuestions());

        for (Question question : all) {
            Set<String> choices = new HashSet<>();
            for (String choice : question.getChoices()) {
                assertTrue(choices.add(choice.trim().toLowerCase()),
                        "Repeated choice '" + choice + "' in: " + question.getQuestionText());
            }
            assertEquals(4, choices.size());
        }
    }

    @Test
    void everyQuestion_hasAValidCorrectAnswer() throws InvalidQuestionException {
        List<Question> all = new ArrayList<>(QuestionBank.loadQuestions());
        all.addAll(QuestionBank.loadBackupQuestions());

        for (Question question : all) {
            int index = question.getCorrectAnsIndex();
            assertTrue(index >= 0 && index <= 3);
            assertEquals(question.getChoices()[index], question.getCorrectAns());
        }
    }

    @Test
    void correctAnswers_areNotAllInTheSamePosition() throws InvalidQuestionException {
        // guards against accidentally making every answer "A" (or any single letter)
        Set<Integer> positions = new HashSet<>();
        for (Question question : QuestionBank.loadQuestions()) {
            positions.add(question.getCorrectAnsIndex());
        }
        assertTrue(positions.size() > 1);
    }

    // ---------- validateQuestions rules ----------

    @Test
    void validate_acceptsAValidList() {
        List<Question> list = new ArrayList<>();
        list.add(q("First?"));
        list.add(q("Second?"));
        list.add(q("Third?"));

        assertDoesNotThrow(() -> { QuestionBank.validateQuestions(list, 3); });
    }

    @Test
    void validate_rejectsWrongSize() {
        List<Question> list = new ArrayList<>();
        list.add(q("First?"));
        list.add(q("Second?"));

        assertThrows(InvalidQuestionException.class, () -> QuestionBank.validateQuestions(list, 3));
        assertThrows(InvalidQuestionException.class, () -> QuestionBank.validateQuestions(list, 1));
    }

    @Test
    void validate_rejectsNullList() {
        assertThrows(InvalidQuestionException.class, () -> QuestionBank.validateQuestions(null, 3));
    }

    @Test
    void validate_rejectsEmptyList() {
        assertThrows(InvalidQuestionException.class,
                () -> QuestionBank.validateQuestions(new ArrayList<>(), 3));
    }

    @Test
    void validate_rejectsANullQuestionInTheList() {
        List<Question> list = new ArrayList<>();
        list.add(q("First?"));
        list.add(null);
        list.add(q("Third?"));

        assertThrows(InvalidQuestionException.class, () -> QuestionBank.validateQuestions(list, 3));
    }

    @Test
    void validate_rejectsDuplicateText() {
        List<Question> list = new ArrayList<>();
        list.add(q("Same question?"));
        list.add(q("Another one?"));
        list.add(q("Same question?"));

        assertThrows(InvalidQuestionException.class, () -> QuestionBank.validateQuestions(list, 3));
    }

    @Test
    void validate_ignoresCaseAndSurroundingSpacesWhenCheckingDuplicates() {
        List<Question> list = new ArrayList<>();
        list.add(q("Same question?"));
        list.add(q("  SAME QUESTION?  "));

        assertThrows(InvalidQuestionException.class, () -> QuestionBank.validateQuestions(list, 2));
    }

    @Test
    void validate_rejectsExpectedSizeOfZeroOrLess() {
        List<Question> list = new ArrayList<>();
        list.add(q("First?"));

        assertThrows(IllegalArgumentException.class, () -> QuestionBank.validateQuestions(list, 0));
        assertThrows(IllegalArgumentException.class, () -> QuestionBank.validateQuestions(list, -5));
    }
}