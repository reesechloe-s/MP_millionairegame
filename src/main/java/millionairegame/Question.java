package millionairegame;

/**
 * The immutable multiple-choice trivia question with four options and a single correct answer index
 * Fields are private and final with defensive array copying and no setters so neither
 * the UI controllers nor game services (like Lifeline Service)
 * can alter a question once created
 * We made it immutable to separate the logic from UI.
 */
public class Question {
    private final String questionText;
    private final String[] choices;
    private final int correctAnsIndex;

    /**
     * Constructs and validates a new trivia question
     *
     * @param questionText the trivia question, cannot be empty
     * @param choices - array of exactly 4 answer options corresponding to A, B, C, D
     * @param correctAnsIndex - zero-based index of the correct answer (0 for A, and so on)
     * @throws IllegalArgumentException if any argument is null, blank, or out of range
     */
    public Question(String questionText, String[] choices, int correctAnsIndex) {
        if (questionText == null || questionText.isBlank()) {
            throw new IllegalArgumentException("Question text cannot be null or blank.");
        }
        if (choices == null || choices.length != 4) {
            throw new IllegalArgumentException("Choices array must contain exactly 4 options.");
        }
        for (String choice: choices) {
            if (choice == null || choice.isBlank()){
                throw new IllegalArgumentException("Individual answer choices cannot be null or blank.");
            }
        }
        if (correctAnsIndex < 0 || correctAnsIndex > 3) {
            throw new IllegalArgumentException("Correct ans index must be between 0 and 3");
        }

        this.questionText = questionText;
        this.choices = choices.clone(); // copy, so changing the caller's array later can't change the question
        this.correctAnsIndex = correctAnsIndex;
    }


    public String getQuestionText() {
        return questionText;
    }
    public String[] getChoices(){
        return choices.clone(); // copy, so callers can't change the question's choices
    }
    public int getCorrectAnsIndex(){
        return correctAnsIndex;
    }

    public String getCorrectAns(){
        return choices[correctAnsIndex];
    }

    public boolean isCorrect(int selectedIndex){
        return selectedIndex == correctAnsIndex;
    }

    // The fields are private final with only getters to make the questions immutable.
    // Neither the controller can overwrite the question, choices, or right answers during the game
    // So setters aren't needed.
}