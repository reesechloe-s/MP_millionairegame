package millionairegame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Provides the static trivia question sets for the game, including the main
 * 15-question ladder (ordered from Q1 easiest to Q15 hardest) and the 3
 * tier-matched backup questions used by the Switch the Question lifeline.
 */
public class QuestionBank {

    /**
     * Loads and validates the 15 main trivia questions
     *
     * @return unmodifiable list of the 15 main questions
     * @throws InvalidQuestionException if the question bank fails validation
     */
    public static List<Question> loadQuestions() throws InvalidQuestionException {
        List<Question> questions = new ArrayList<>();
        try {
            // Q1
            questions.add(new Question("What is the national flower of the Philippines?",
                    new String[]{"Rose", "Ilang-ilang", "Sampaguita", "Rosas"}, 2));

            // Q2
            questions.add(new Question("In Java, which keyword is used to create a new object from a class?",
                    new String[]{"new", "this", "self", "object"}, 0));

            // Q3
            questions.add(new Question("Which Philippine currency bill features Manuel Roxas?",
                    new String[]{"500 Pesos", "100 Pesos", "50 pesos", "20 pesos"}, 1));

            // Q4
            questions.add(new Question("Who is the first computer programmer?",
                    new String[]{"Charles Babbage", "Mark Zuckerberg", "Steve Jobs", "Ada Lovelace"}, 3));

            // Q5
            questions.add(new Question("Which Philippine island province is famous for the Philippine tarsier?",
                    new String[]{"Cebu", "Bohol", "Palawan", "Siquijor"}, 1));

            // Q6
            questions.add(new Question("Which data structure follows the Last-In, First-Out (LIFO) principle?",
                    new String[]{"Arrays", "Queue", "Graph", "Stack"}, 3));

            // Q7
            questions.add(new Question("What is the title of the latest song released by the Darling K-pop idol from Las Piñas?",
                    new String[]{"Lapit nang Lapit", "Swicy", "Closer", "Bakit Lumayo?"}, 2));

            // Q8
            questions.add(new Question("In Object-Oriented Programming, what do you call the mechanism where a subclass inherits attributes and methods from a superclass?",
                    new String[]{"Inheritance", "Encapsulation", "Polymorphism", "Abstraction"}, 0));

            // Q9
            questions.add(new Question("Which OPM artist is behind the chart-topping hits 'Tingin', 'Multo', and 'Estranghero'?",
                    new String[]{"Ben&Ben", "Cup of Joe", "Lola Amour", "Maki"}, 1));

            // Q10
            questions.add(new Question("In May 2000, what was the exact subject line of the computer worm created in Manila that infected millions of Windows PCs worldwide?",
                    new String[]{"IMISSYOU", "FREE HALO-HALO", "YOU-WON-A-PRIZE", "ILOVEYOU"}, 3));

            // Q11
            questions.add(new Question("What is the average-case time complexity of binary search on a sorted array of n elements?",
                    new String[]{"O(n)", "O(log n)", "O(nlogn)", "O(1)"}, 1));

            // Q12
            questions.add(new Question("By default, which TCP/UDP port does Microsoft's Remote Desktop Protocol (RDP) listen on for incoming remote graphical sessions?",
                    new String[]{"Port 22", "Port 445", "Port 3389", "Port 5900"}, 2));

            // Q13
            questions.add(new Question("Which college was attended by Onel de Guzman, the creator of the 2000 ILOVEYOU computer worm?",
                    new String[]{"MAPUA", "UP Manila", "STI College", "AMA Computer College"}, 3));

            // Q14
            questions.add(new Question("What is the oldest surviving historical document found in the Philippines, dated 900 AD and written in Old Malay using Kawi script?",
                    new String[]{"Boxer Codex", "Laguna Copperplate Inscription", "Doctrina Christiana", "Maragtas"}, 1));

            // Q15
            questions.add(new Question("Who is the Cagayan-born Filipino engineer and tech pioneer credited with developing the first single-chip graphical user interface (GUI) accelerator for personal computers?",
                    new String[]{"Ruahden Dang-awan", "Julian Banzon", "Diosdado Banatao", "Eduardo San Juan"}, 2));
        } catch (IllegalArgumentException e) {
            throw new InvalidQuestionException("Failed to build question bank: " + e.getMessage());
        }

        validateQuestions(questions, 15); // validate that the questions are 15 in total
        return Collections.unmodifiableList(questions); // return the unmodifiable list
    }

    /**
     * Loads and validates the 3 backup questions for the Switch the Question lifeline,
     * one per difficulty tier: index 0 = easy (Q1–Q5), index 1 = medium (Q6–Q10),
     * index 2 = hard (Q11–Q15).
     *
     * @return unmodifiable list of 3 backup questions
     * @throws InvalidQuestionException if the backup questions fail validation
     */
    public static List<Question> loadBackupQuestions() throws InvalidQuestionException {
        List<Question> backupQuestions = new ArrayList<>();
        try {
            // Backup for easy round (Q1 - Q5) - tier 0
            backupQuestions.add(new Question("When is Bonifacio Day celebrated?",
                    new String[]{"Dec 30", "Nov 30", "Sept 30", "Oct 30"}, 1));

            // Backup for medium round (Q6 - Q10) - tier 1
            backupQuestions.add(new Question("Which town in Zambales is home to Casa San Miguel and is known for hosting the Pundaquit Festival?",
                    new String[]{"San Antonio", "Castillejos", "Masinloc", "Candelaria"}, 0));

            // Backup for hard round (Q11 - Q15) - tier 2
            backupQuestions.add(new Question("Which is the default access modifier in Java?",
                    new String[]{"private", "public", "protected", "package private"}, 3));

        } catch (IllegalArgumentException e) {
            throw new InvalidQuestionException("Failed to build backup questions: " + e.getMessage());
        }

        validateQuestions(backupQuestions, 3); // validate that there are 3 backup questions
        return Collections.unmodifiableList(backupQuestions);
    }

    // Ensures the list matches expectedSize, contains no null entries, and has no duplicate question prompts
    static void validateQuestions(List<Question> questions, int expectedSize) throws InvalidQuestionException {
        if (expectedSize <= 0) {
            throw new IllegalArgumentException("Expected size must be greater than 0.");
        }
        if (questions == null || questions.size() != expectedSize) {
            throw new InvalidQuestionException("Question bank must contain exactly " + expectedSize + " questions.");
        }

        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i) == null) {
                throw new InvalidQuestionException("Question at slot " + (i + 1) + " is empty.");
            }

            String currentQ = questions.get(i).getQuestionText().trim();
            for (int j = 0; j < i; j++) {
                String previousQ = questions.get(j).getQuestionText().trim();
                if (currentQ.equalsIgnoreCase(previousQ)) {
                    throw new InvalidQuestionException("Duplicate question found.");
                }
            }
        }
    }
}