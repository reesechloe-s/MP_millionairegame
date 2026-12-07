package millionairegame;

/**
 * Thrown when the question bank fails validation (e.g., missing questions,
 * invalid answer indices, or malformed data) while loading a game session.
 * Extends Exception (checked) so the UI controller is forced to handle data
 * errors gracefully on startup rather than crashing the application.
 */
public class InvalidQuestionException extends Exception {
    public InvalidQuestionException(String s){
        super(s);
    }
}
