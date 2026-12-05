package millionairegame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LifelineServiceTest {

    private LifelineService service;
    private Question question;

    @BeforeEach
    void setUp() {
        service = new LifelineService();
        // Correct answer is index 1 ("B: Second")
        question = new Question("Sample question?",
                new String[]{"First", "Second", "Third", "Fourth"}, 1);
    }

    // 50:50

    @Test
    void testFiftyFifty() {
        int[] hidden = service.useFiftyFifty(question);

        assertEquals(2, hidden.length);
        assertNotEquals(hidden[0], hidden[1]);
        assertNotEquals(1, hidden[0]); // never hides the right answer
        assertNotEquals(1, hidden[1]);
        assertTrue(service.isFiftyFiftyUsed());

        // Cannot be used twice
        assertThrows(LifelineAlreadyUsedException.class, () -> service.useFiftyFifty(question));
    }

    // Phone a Friend

    @Test
    void testPhoneAFriend() {
        String result = service.usePhoneAFriend(question, 2);

        assertTrue(result.startsWith("Your friend chose "));
        assertTrue(result.endsWith("% sure."));
        assertTrue(service.isPhoneAFriendUsed());

        // Cannot be used twice
        assertThrows(LifelineAlreadyUsedException.class, () -> service.usePhoneAFriend(question, 2));
    }

    @Test
    void testPhoneAFriendAfterFiftyFifty() {
        int[] hidden = service.useFiftyFifty(question);
        char[] letters = {'A', 'B', 'C', 'D'};

        String result = service.usePhoneAFriend(question, 7);

        // Friend must never pick either of the two hidden choices
        assertFalse(result.contains("chose " + letters[hidden[0]] + ":"));
        assertFalse(result.contains("chose " + letters[hidden[1]] + ":"));
    }

    // Ask the Audience

    @Test
    void testAskTheAudience() {
        String result = service.useAskTheAudience(question, 2);

        // Parse "A: 10% | B: 70% | C: 10% | D: 10%"
        String[] parts = result.split(" \\| ");
        int total = 0;
        for (String part : parts) {
            int percent = Integer.parseInt(part.substring(3, part.length() - 1));
            total += percent;
        }

        assertEquals(100, total);
        assertTrue(service.isAskTheAudienceUsed());

        // Cannot be used twice
        assertThrows(LifelineAlreadyUsedException.class, () -> service.useAskTheAudience(question, 2));
    }

    @Test
    void testAskTheAudienceAfterFiftyFifty() {
        int[] hidden = service.useFiftyFifty(question);
        char[] letters = {'A', 'B', 'C', 'D'};

        String result = service.useAskTheAudience(question, 7);

        // Both hidden choices must get 0%
        assertTrue(result.contains(letters[hidden[0]] + ": 0%"));
        assertTrue(result.contains(letters[hidden[1]] + ": 0%"));
    }

    // Switch the Question

    @Test
    void testSwitchQuestion() {
        Question easyBackup = new Question("Easy?", new String[]{"A", "B", "C", "D"}, 0);
        Question medBackup = new Question("Med?", new String[]{"A", "B", "C", "D"}, 1);
        Question hardBackup = new Question("Hard?", new String[]{"A", "B", "C", "D"}, 2);
        List<Question> backups = List.of(easyBackup, medBackup, hardBackup);

        assertSame(medBackup, service.useSwitchQuestion(7, backups));
        assertTrue(service.isSwitchTheQuestionUsed());

        // Cannot be used twice
        assertThrows(LifelineAlreadyUsedException.class, () -> service.useSwitchQuestion(7, backups));
    }

    // Validation & Reset

    @Test
    void testInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> service.useFiftyFifty(null));
        assertThrows(IllegalArgumentException.class, () -> service.usePhoneAFriend(null, 0));
        assertThrows(IllegalArgumentException.class, () -> service.usePhoneAFriend(question, -1));
        assertThrows(IllegalArgumentException.class, () -> service.useAskTheAudience(question, 15));
        assertThrows(IllegalArgumentException.class, () -> service.useSwitchQuestion(0, null));
    }

    @Test
    void testReset() {
        List<Question> backups = List.of(question, question, question);

        service.useFiftyFifty(question);
        service.usePhoneAFriend(question, 0);
        service.useAskTheAudience(question, 0);
        service.useSwitchQuestion(0, backups);

        service.reset();

        assertFalse(service.isFiftyFiftyUsed());
        assertFalse(service.isPhoneAFriendUsed());
        assertFalse(service.isAskTheAudienceUsed());
        assertFalse(service.isSwitchTheQuestionUsed());
    }
}