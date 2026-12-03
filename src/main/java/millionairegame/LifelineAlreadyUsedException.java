package millionairegame;

/**
 * Thrown when a player attempts to use a lifeline that has already been consumed during the current game session.
 *
 * extends RuntimeException instead of exception so that the UI controller does not require try-catch code, as the
 * JavaFX buttons are already disabled immediately after use.
 */
public class LifelineAlreadyUsedException extends RuntimeException {
    public LifelineAlreadyUsedException(String s){
        super(s);
    }
}
