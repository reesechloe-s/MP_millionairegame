package millionairegame;

public class QuestionBank {
    /**
     * Bank of 15 trivia questions ordered by increasing difficulty, from Q1 (easiest) to Q15 (the million peso question)
     * @return array of 15 questions
     */
    public static Question[] loadQuestions() throws InvalidQuestionException {
        Question[] questions;
        try {
            questions = new Question[] {
                    // Q1
                    new Question("What is the national flower of the Philippines?",
                            new String[]{"Rose", "Ilang-ilang", "Sampaguita", "Rosas"}, 2),

                    // Q2
                    new Question("In Java, which keyword is used to create a new object from a class?",
                            new String[]{"new", "this", "self", "object"}, 0),

                    // Q3
                    new Question("Which Philippine currency bill features Manuel Roxas?",
                            new String[]{"500 Pesos", "100 Pesos", "50 pesos", "20 pesos"}, 1),

                    // Q4
                    new Question("Who is the first computer programmer?",
                            new String[]{"Charles Babbage", "Mark Zuckerberg", "Steve Jobs", "Ada Lovelace"}, 3),

                    // Q5
                    new Question("Which Philippine island province is famous for the Philippine tarsier?",
                            new String[]{"Cebu", "Bohol", "Palawan", "Siquijor"}, 1),

                    // Q6
                    new Question("Which data structure follows the Last-In, First-Out (LIFO) principle?",
                            new String[]{"Arrays", "Queue", "Graph", "Stack"}, 3),

                    // Q7
                    new Question("What is the title of the latest song released by the Darling K-pop idol from Las Piñas?",
                            new String[]{"Lapit nang Lapit", "Swicy", "Closer", "Bakit Lumayo?"}, 2),

                    // Q8
                    new Question("In Object-Oriented Programming, what do you call the mechanism where a subclass inherits attributes and methods from a superclass?",
                            new String[]{"Inheritance", "Encapsulation", "Polymorphism", "Abstraction"}, 0),

                    // Q9
                    new Question("Which OPM artist is behind the chart-topping hits 'Tingin', 'Multo', and 'Estranghero'?",
                            new String[]{"Ben&Ben", "Cup of Joe", "Lola Amour", "Maki"}, 1),

                    // Q10
                    new Question("In May 2000, what was the exact subject line of the computer worm created in Manila that infected millions of Windows PCs worldwide?",
                            new String[]{"IMISSYOU", "FREE HALO-HALO", "YOU-WON-A-PRIZE", "ILOVEYOU"}, 3),

                    // Q11
                    new Question("What is the average-case time complexity of binary search on a sorted array of n elements?",
                            new String[]{"O(n)", "O(log n)", "O(nlogn)", "O(1)"}, 1),

                    // Q12
                    new Question("Which town in Zambales is home to Casa San Miguel and is known for hosting the Pundaquit Festival?",
                            new String[]{"San Antonio", "Castillejos", "Masinloc", "Candelaria"}, 0),

                    // Q13
                    new Question("Which college was attended by Onel de Guzman, the creator of the 2000 ILOVEYOU computer worm?",
                            new String[]{"MAPUA", "UP Manila", "STI College", "AMA Computer College"}, 3),

                    // Q14
                    new Question("What is the oldest surviving historical document found in the Philippines, dated 900 AD and written in Old Malay using Kawi script?",
                            new String[]{"Boxer Codex", "Laguna Copperplate Inscription", "Doctrina Christiana", "Maragtas"}, 1),

                    // Q15
                    new Question("Who is the Cagayan-born Filipino engineer and tech pioneer credited with developing the first single-chip graphical user interface (GUI) accelerator for personal computers?",
                            new String[]{"Ruahden Dang-awan", "Julian Banzon", "Diosdado Banatao", "Eduardo San Juan"}, 2)
            };
        } catch (IllegalArgumentException e) {
            throw new InvalidQuestionException("Failed to build question bank: " + e.getMessage());
        }

        validateQuestions(questions, 15);
        return questions;
    }

    public static Question[] loadBackupQuestions() throws InvalidQuestionException {
        Question[] backupQuestions;
        try {
            backupQuestions = new Question[] {
                    // backup for easy round (Q1 - 5)
                    new Question("When is Bonifacio Day celebrated?",
                            new String[]{"Dec 30", "Nov 30", "Sept 30", "Oct 30"}, 0),
                    // backup for medium round (Q6 - 10)
                    new Question("Which is the default access modifier in Java?",
                            new String[]{"private", "public", "protected", "package private"}, 3),
                    // backup for hard round (Q11 - 15)
                    new Question("By default, which TCP/UDP port does Microsoft's Remote Desktop Protocol (RDP) listen on for incoming remote  graphical sessions?",
                            new String[]{"Port 22", "Port 445", "Port 3389", "Port 5900"}, 2)

            };
        } catch (IllegalArgumentException e) {
            throw new InvalidQuestionException("Failed to build backup questions: " + e.getMessage());
        }

        validateQuestions(backupQuestions, 3);
        return backupQuestions;
    }

    static void validateQuestions(Question[] questions, int expectedSize) throws InvalidQuestionException {
        if (expectedSize <= 0) {
            throw new IllegalArgumentException("Expected size must be greater than 0.");
        }
        if (questions == null || questions.length != 15) {
            throw new InvalidQuestionException("Question bank must contain exactly 15 questions");
        }

        for (int i = 0; i < questions.length; i++){
            if (questions[i] == null) {
                throw new InvalidQuestionException("Question at slot " + (i + 1) + " is empty.");
            }

            String currentQ = questions[i].getQuestionText().trim();
            for (int j = 0; j < i; j++){
                String previousQ = questions[j].getQuestionText().trim();
                if (currentQ.equalsIgnoreCase(previousQ)) {
                    throw new InvalidQuestionException("Duplicate question found.");
                }
            }
        }
    }
}