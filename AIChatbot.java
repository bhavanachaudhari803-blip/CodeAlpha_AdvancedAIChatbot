
import java.util.Scanner;
import java.util.ArrayList;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.io.FileReader;
import java.io.BufferedReader;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class AIChatbot {

    // Smart FAQ Matching
    public static String getFAQAnswer(String input) {

        if (input.contains("java")) {
            return "Java is an object-oriented programming language.";
        }

        if (input.contains("python")) {
            return "Python is a simple and powerful programming language.";
        }

        if (input.contains("artificial intelligence") || input.contains("what is ai")) {
            return "AI stands for Artificial Intelligence. It enables machines to perform tasks that normally require human intelligence.";
        }

        if (input.contains("chatbot")) {
            return "A chatbot is a program that communicates with users.";
        }

        if (input.contains("purpose")) {
            return "I help users by answering basic questions.";
        }

        return null;
    }

    // Save conversation
    public static void saveHistory(ArrayList<String> history) {

        try (PrintWriter writer = new PrintWriter(
                new FileWriter("chat_history.txt"))) {

            for (String message : history) {
                writer.println(message);
            }

            System.out.println("Conversation saved successfully!");

        } catch (IOException e) {
            System.out.println("Error saving conversation: " + e.getMessage());
        }
    }

    // Load previous conversation
    public static void loadHistory(ArrayList<String> history) {

        try (BufferedReader reader = new BufferedReader(
                new FileReader("chat_history.txt"))) {

            String line;

            while ((line = reader.readLine()) != null) {
                history.add(line);
            }

            System.out.println("Previous conversation loaded successfully!");

        } catch (IOException e) {
            System.out.println("No previous conversation found.");
        }
    }

    // Typing indicator
    public static void typingIndicator() {

        System.out.println("Bot is typing...");

        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Get current date
    public static String getCurrentDate() {

        LocalDate date = LocalDate.now();

        return date.format(
            DateTimeFormatter.ofPattern("dd-MM-yyyy")
        );
    }

    // Get current time
    public static String getCurrentTime() {

        LocalTime time = LocalTime.now();

        return time.format(
            DateTimeFormatter.ofPattern("hh:mm a")
        );
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        ArrayList<String> history = new ArrayList<>();

        loadHistory(history);

        System.out.println("\n================================");
        System.out.println("       ADVANCED AI CHATBOT");
        System.out.println("================================");
        System.out.println("Type 'faq' to see FAQs");
        System.out.println("Type 'help' for commands");
        System.out.println("Type 'history' to see conversation");
        System.out.println("Type 'exit' to close chatbot");

        while (true) {

            System.out.print("\nYou: ");
            String input = sc.nextLine().toLowerCase().trim();

            if (input.isEmpty()) {
                System.out.println("Bot: Please enter a message.");
                continue;
            }

            String response;

            if (input.equals("exit")) {

                response = "Goodbye! Have a nice day.";

                typingIndicator();
                System.out.println("Bot: " + response);

                history.add("You: " + input);
                history.add("Bot: " + response);

                saveHistory(history);
                break;
            }

            if (input.equals("history")) {

                System.out.println("\n===== CONVERSATION HISTORY =====");

                for (String message : history) {
                    System.out.println(message);
                }

                continue;
            }

            if (input.equals("faq")) {

                System.out.println("\n===== FREQUENTLY ASKED QUESTIONS =====");
                System.out.println("1. What is Java?");
                System.out.println("2. What is Python?");
                System.out.println("3. What is AI?");
                System.out.println("4. What is a Chatbot?");
                System.out.println("5. What is your purpose?");

                response = "You can explore these frequently asked questions!";

            } else if (input.equals("help")) {

                response = "Commands: faq, history, help, exit. You can also ask me about Java, Python and AI.";

            } else if (input.contains("good morning")) {

                response = "Good morning! Have a wonderful day.";

            } else if (input.contains("good evening")) {

                response = "Good evening! How can I help you?";

            } else if (input.equals("what can you do") || input.equals("your features")) {

                response = "I can answer FAQs, recognize common questions, save conversations, load previous chats and show date and time.";

            } else if (input.contains("date")) {

                response = "Today's date is " + getCurrentDate();

            } else if (input.contains("time")) {

                response = "Current time is " + getCurrentTime();

            } else {

                String faqAnswer = getFAQAnswer(input);

                if (faqAnswer != null) {
                    response = faqAnswer;
                } else if (input.equals("hello") || input.equals("hi") || input.equals("hey")) {
                    response = "Hello! How can I help you?";
                } else if (input.contains("how are you")) {
                    response = "I am fine. Thank you!";
                } else if (input.contains("your name")) {
                    response = "I am your Java AI Chatbot.";
                } else if (input.contains("thank")) {
                    response = "You're welcome!";
                } else if (input.contains("bye") || input.contains("goodbye")) {
                    response = "Goodbye! Have a nice day.";
                } else {
                    response = "Sorry, I don't understand. Try typing 'help' or asking another question.";
                }
            }

            typingIndicator();

            System.out.println("Bot: " + response);

            history.add("You: " + input);
            history.add("Bot: " + response);
        }

        sc.close();
    }
}
