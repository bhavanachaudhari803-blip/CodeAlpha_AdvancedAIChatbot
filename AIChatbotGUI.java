
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class AIChatbotGUI extends JFrame {

    private JTextArea chatArea;
    private JTextField inputField;
    private ArrayList<String> history;

    private int totalQuestions = 0;
    private int answeredQuestions = 0;
    private int unansweredQuestions = 0;

    private Timer typingTimer;
    private String currentResponse;
    private int typingIndex;

    private final String HISTORY_FILE = "chat_history.txt";

    public AIChatbotGUI() {

        history = loadHistory();

        setTitle("Advanced AI Chatbot");
        setSize(850, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel("ADVANCED AI CHATBOT", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(new Color(40, 80, 160));
        heading.setBorder(BorderFactory.createEmptyBorder(15, 5, 10, 5));
        add(heading, BorderLayout.NORTH);

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Arial", Font.PLAIN, 15));
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);

        add(new JScrollPane(chatArea), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));

        inputField = new JTextField();
        inputField.setFont(new Font("Arial", Font.PLAIN, 15));

        JButton sendButton = new JButton("Send");
        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());

        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton clearButton = new JButton("Clear Chat");
        JButton statsButton = new JButton("Statistics");
        JButton exportButton = new JButton("Export Chat");
        JButton pdfButton = new JButton("Save as PDF");
        JButton faqButton = new JButton("FAQ Categories");
        JButton aboutButton = new JButton("About Chatbot");

        clearButton.addActionListener(e -> clearChat());
        statsButton.addActionListener(e -> showStatistics());
        exportButton.addActionListener(e -> exportChat());
        pdfButton.addActionListener(e -> saveChatAsPDF());
        faqButton.addActionListener(e -> showFAQCategories());
        aboutButton.addActionListener(e -> showAbout());

        buttonPanel.add(clearButton);
        buttonPanel.add(statsButton);
        buttonPanel.add(exportButton);
        buttonPanel.add(pdfButton);
        buttonPanel.add(faqButton);
        buttonPanel.add(aboutButton);

        bottomPanel.add(inputPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        chatArea.append("Bot: Welcome to Advanced AI Chatbot!\n");
        chatArea.append("Bot: Type 'help' to see available commands.\n\n");

        if (!history.isEmpty()) {
            chatArea.append("Bot: Previous conversation history loaded.\n\n");
        }

        setVisible(true);
    }

    private void sendMessage() {

        String message = inputField.getText().trim();

        if (message.isEmpty()) {
            return;
        }

        inputField.setText("");
        chatArea.append("You: " + message + "\n");

        totalQuestions++;

        String response = getResponse(message);

        if (response.startsWith("UNKNOWN:")) {
            unansweredQuestions++;
            response = response.substring(8);
        } else {
            answeredQuestions++;
        }

        history.add("You: " + message);
        history.add("Bot: " + response);

        saveHistory();
        startTypingEffect(response);
    }

    private void startTypingEffect(String response) {

        if (typingTimer != null && typingTimer.isRunning()) {
            typingTimer.stop();
        }

        currentResponse = response;
        typingIndex = 0;

        chatArea.append("Bot: ");

        typingTimer = new Timer(20, e -> {

            if (typingIndex < currentResponse.length()) {

                chatArea.append(
                    String.valueOf(currentResponse.charAt(typingIndex))
                );

                typingIndex++;
                chatArea.setCaretPosition(
                    chatArea.getDocument().getLength()
                );

            } else {

                typingTimer.stop();
                chatArea.append("\n\n");
            }
        });

        typingTimer.start();
    }

    private String normalize(String message) {

        return message.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9 ]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private String getResponse(String message) {

        String input = normalize(message);

        if (input.equals("exit")) {
            return "Goodbye! Thank you for using Advanced AI Chatbot.";
        }

        if (input.equals("help")) {
            return "Available commands:\n"
                    + "1. faq - View FAQ topics\n"
                    + "2. categories - View FAQ categories\n"
                    + "3. history - View conversation history\n"
                    + "4. stats - View chatbot statistics\n"
                    + "5. date - Display current date\n"
                    + "6. time - Display current time\n"
                    + "7. exit - Close chatbot";
        }

        if (input.equals("faq")) {
            return "Available FAQ topics:\n"
                    + "Java, Python, AI, Machine Learning, OOP,\n"
                    + "SQL, DBMS, HTML, CSS, JavaScript,\n"
                    + "Operating System, Cloud Computing,\n"
                    + "Cybersecurity and Software Engineering.";
        }

        if (input.equals("categories")) {
            return "Click the FAQ Categories button to explore topics.";
        }

        if (input.equals("history")) {
            return getHistory();
        }

        if (input.equals("stats")) {
            return buildStatistics();
        }

        if (input.equals("date")) {
            return "Today's date: " +
                    LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern("dd-MM-yyyy")
                    );
        }

        if (input.equals("time")) {
            return "Current time: " +
                    LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern("hh:mm:ss a")
                    );
        }

        if (input.contains("hello") || input.contains("hi")
                || input.contains("hey")) {
            return "Hello! How can I help you today?";
        }

        if (input.contains("how are you")) {
            return "I am doing well! Thank you for asking. How can I help you?";
        }

        if (input.contains("your name")) {
            return "I am Advanced AI Chatbot, created using Java.";
        }

        if (input.contains("thank")) {
            return "You're welcome! Happy to help you.";
        }

        if (input.contains("bye") || input.contains("goodbye")) {
            return "Goodbye! Have a great day.";
        }

        if (input.contains("java")) {
            return "Java is an object-oriented programming language. "
                    + "It is platform-independent and widely used for "
                    + "desktop, web and Android development.";
        }

        if (input.contains("python")) {
            return "Python is a high-level programming language known "
                    + "for its simple syntax. It is used in AI, machine "
                    + "learning, automation and web development.";
        }

        if (input.contains("machine learning") || input.equals("ml")) {
            return "Machine Learning is a branch of AI that allows "
                    + "computers to learn patterns from data and make "
                    + "predictions.";
        }

        if (input.contains("artificial intelligence") || input.equals("ai")) {
            return "AI stands for Artificial Intelligence. It enables "
                    + "machines to perform tasks that normally require "
                    + "human intelligence.";
        }

        if (input.contains("oop") || input.contains("object oriented")) {
            return "OOP stands for Object-Oriented Programming. "
                    + "Its four main principles are Encapsulation, "
                    + "Inheritance, Polymorphism and Abstraction.";
        }

        if (input.contains("sql")) {
            return "SQL stands for Structured Query Language. "
                    + "It is used to store, retrieve and manage data "
                    + "in relational databases.";
        }

        if (input.contains("dbms") || input.contains("database")) {
            return "DBMS stands for Database Management System. "
                    + "It helps users create, store, organize and "
                    + "manage data efficiently.";
        }

        if (input.contains("html")) {
            return "HTML stands for HyperText Markup Language. "
                    + "It is used to create the structure of web pages.";
        }

        if (input.contains("css")) {
            return "CSS stands for Cascading Style Sheets. "
                    + "It controls the appearance and layout of web pages.";
        }

        if (input.contains("javascript")) {
            return "JavaScript is a programming language used to make "
                    + "web pages interactive and dynamic.";
        }

        if (input.contains("operating system") || input.equals("os")) {
            return "An Operating System is system software that manages "
                    + "computer hardware, software and resources. "
                    + "Examples include Windows and Linux.";
        }

        if (input.contains("cloud computing")) {
            return "Cloud Computing provides computing services such "
                    + "as storage, servers and databases over the internet.";
        }

        if (input.contains("cybersecurity")) {
            return "Cybersecurity protects computers, networks and data "
                    + "from unauthorized access and digital threats.";
        }

        if (input.contains("software engineering")) {
            return "Software Engineering is the systematic approach "
                    + "to designing, developing, testing and maintaining "
                    + "software.";
        }

        return "UNKNOWN:I am still learning. Please try another question "
                + "or type 'help' to see available commands.";
    }

    private void clearChat() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Do you want to clear the visible chat?",
                "Clear Chat",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            chatArea.setText("");
            chatArea.append("Bot: Chat screen cleared.\n");
            chatArea.append("Bot: Saved conversation history is preserved.\n\n");
        }
    }

    private void showFAQCategories() {

        String[] categories = {
            "Java Programming",
            "Python Programming",
            "AI and Machine Learning",
            "Database and SQL",
            "Web Development"
        };

        String selected = (String) JOptionPane.showInputDialog(
                this,
                "Select an FAQ category:",
                "FAQ Categories",
                JOptionPane.QUESTION_MESSAGE,
                null,
                categories,
                categories[0]
        );

        if (selected == null) {
            return;
        }

        JTextArea area = new JTextArea(getCategoryContent(selected), 15, 40);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Arial", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(area);

        JOptionPane.showMessageDialog(
                this,
                scrollPane,
                selected,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private String getCategoryContent(String category) {

        switch (category) {

            case "Java Programming":
                return "JAVA PROGRAMMING FAQ\n\n"
                        + "1. What is Java?\n"
                        + "Java is an object-oriented programming language.\n\n"
                        + "2. What is JVM?\n"
                        + "JVM executes Java bytecode.\n\n"
                        + "3. What is a class?\n"
                        + "A class is a blueprint for creating objects.\n\n"
                        + "4. What is an object?\n"
                        + "An object is an instance of a class.";

            case "Python Programming":
                return "PYTHON PROGRAMMING FAQ\n\n"
                        + "1. What is Python?\n"
                        + "Python is a high-level programming language.\n\n"
                        + "2. What is a variable?\n"
                        + "A variable stores a value.\n\n"
                        + "3. What is a list?\n"
                        + "A list stores multiple items in one variable.";

            case "AI and Machine Learning":
                return "AI AND MACHINE LEARNING FAQ\n\n"
                        + "1. What is AI?\n"
                        + "AI means Artificial Intelligence.\n\n"
                        + "2. What is Machine Learning?\n"
                        + "ML allows computers to learn from data.\n\n"
                        + "3. What is Deep Learning?\n"
                        + "Deep Learning uses multi-layer neural networks.";

            case "Database and SQL":
                return "DATABASE AND SQL FAQ\n\n"
                        + "1. What is DBMS?\n"
                        + "DBMS manages databases.\n\n"
                        + "2. What is SQL?\n"
                        + "SQL is used to manage relational databases.\n\n"
                        + "3. What is a primary key?\n"
                        + "A primary key uniquely identifies a record.";

            case "Web Development":
                return "WEB DEVELOPMENT FAQ\n\n"
                        + "1. What is HTML?\n"
                        + "HTML creates the structure of web pages.\n\n"
                        + "2. What is CSS?\n"
                        + "CSS styles web pages.\n\n"
                        + "3. What is JavaScript?\n"
                        + "JavaScript adds interactivity to web pages.";

            default:
                return "No information available.";
        }
    }

    private String buildStatistics() {

        return "CHATBOT STATISTICS\n\n"
                + "Total Questions: " + totalQuestions + "\n"
                + "Answered Questions: " + answeredQuestions + "\n"
                + "Unanswered Questions: " + unansweredQuestions;
    }

    private void showStatistics() {

        JOptionPane.showMessageDialog(
                this,
                buildStatistics(),
                "Chatbot Statistics",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void showAbout() {

        String about = "ADVANCED AI CHATBOT\n\n"
                + "Project Name: Advanced AI Chatbot\n"
                + "Programming Language: Java\n"
                + "GUI Technology: Java Swing\n"
                + "Data Structure: ArrayList\n"
                + "File Handling: Text File\n"
                + "PDF Generation: Built-in Java\n\n"
                + "MAIN FEATURES\n"
                + "• FAQ System\n"
                + "• Multiple FAQ Categories\n"
                + "• Conversation History\n"
                + "• Chatbot Statistics\n"
                + "• Export Chat\n"
                + "• Save Chat as PDF\n"
                + "• Typing Effect\n"
                + "• Date and Time Commands\n\n"
                + "Developer: Bhavana Chaudhari";

        JOptionPane.showMessageDialog(
                this,
                about,
                "About Chatbot",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void exportChat() {

        if (history.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "There is no conversation to export."
            );
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Chat");
        fileChooser.setSelectedFile(new File("Chat_Conversation.txt"));

        int result = fileChooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            File file = fileChooser.getSelectedFile();

            if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".txt")) {
                file = new File(file.getAbsolutePath() + ".txt");
            }

            try (PrintWriter writer = new PrintWriter(
                    new FileWriter(file))) {

                writer.println("ADVANCED AI CHATBOT - CONVERSATION");
                writer.println("==================================\n");

                for (String entry : history) {
                    writer.println(entry);
                }

                JOptionPane.showMessageDialog(
                        this,
                        "Chat exported successfully!"
                );

            } catch (IOException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Error exporting chat: " + ex.getMessage()
                );
            }
        }
    }

    // PDF EXPORT - NO EXTERNAL LIBRARY REQUIRED

    private void saveChatAsPDF() {

        if (history.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "There is no conversation to save as PDF."
            );
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Chat as PDF");

        fileChooser.setSelectedFile(
                new File("Chat_Conversation.pdf")
        );

        int result = fileChooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = fileChooser.getSelectedFile();

        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            file = new File(file.getAbsolutePath() + ".pdf");
        }

        try {
            createPDF(file);
            JOptionPane.showMessageDialog(
                    this,
                    "PDF saved successfully!\n\nLocation:\n"
                            + file.getAbsolutePath(),
                    "PDF Export Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "PDF creation failed: " + ex.getMessage(),
                    "PDF Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void createPDF(File file) throws IOException {

        List<String> lines = new ArrayList<>();

        lines.add("ADVANCED AI CHATBOT");
        lines.add("CONVERSATION HISTORY");
        lines.add("");
        lines.add("Generated: " +
                LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a")
                ));
        lines.add("----------------------------------------");
        lines.add("");

        for (String entry : history) {
            String[] parts = entry.split("\\n", -1);

            for (String part : parts) {
                lines.addAll(wrapText(part, 85));
            }

            lines.add("");
        }

        // Each PDF page contains up to 45 text lines.
        List<List<String>> pages = new ArrayList<>();

        for (int i = 0; i < lines.size(); i += 45) {
            pages.add(
                    new ArrayList<>(
                            lines.subList(
                                    i,
                                    Math.min(i + 45, lines.size())
                            )
                    )
            );
        }

        if (pages.isEmpty()) {
            pages.add(new ArrayList<>());
        }

        writePDFFile(file, pages);
    }

    private List<String> wrapText(String text, int maxLength) {

        List<String> result = new ArrayList<>();

        if (text.isEmpty()) {
            result.add("");
            return result;
        }

        while (text.length() > maxLength) {
            int breakAt = text.lastIndexOf(' ', maxLength);

            if (breakAt <= 0) {
                breakAt = maxLength;
            }

            result.add(text.substring(0, breakAt));
            text = text.substring(breakAt).trim();
        }

        if (!text.isEmpty()) {
            result.add(text);
        }

        return result;
    }

    private String escapePDFText(String text) {

        StringBuilder result = new StringBuilder();

        for (char c : text.toCharArray()) {

            // Basic PDF standard font support.
            if (c < 32 || c > 126) {
                result.append('?');
            } else if (c == '(' || c == ')' || c == '\\') {
                result.append('\\').append(c);
            } else {
                result.append(c);
            }
        }

        return result.toString();
    }

    private void writePDFFile(File file, List<List<String>> pages)
            throws IOException {

        int pageCount = pages.size();
        int totalObjects = 3 + (pageCount * 2);

        StringBuilder pdf = new StringBuilder();

        pdf.append("%PDF-1.4\n");

        List<Integer> offsets = new ArrayList<>();
        offsets.add(0);

        // Object 1: Catalog
        addPDFObject(
                pdf,
                offsets,
                1,
                "<< /Type /Catalog /Pages 2 0 R >>"
        );

        // Object 2: Pages collection
        StringBuilder kids = new StringBuilder();

        for (int i = 0; i < pageCount; i++) {
            int pageObjectId = 4 + (i * 2);
            kids.append(pageObjectId).append(" 0 R ");
        }

        addPDFObject(
                pdf,
                offsets,
                2,
                "<< /Type /Pages /Kids ["
                        + kids
                        + "] /Count "
                        + pageCount
                        + " >>"
        );

        // Object 3: Standard PDF font
        addPDFObject(
                pdf,
                offsets,
                3,
                "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>"
        );

        // Page and content objects
        for (int i = 0; i < pageCount; i++) {

            int pageObjectId = 4 + (i * 2);
            int contentObjectId = pageObjectId + 1;

            StringBuilder stream = new StringBuilder();

            stream.append("BT\n");
            stream.append("/F1 11 Tf\n");
            stream.append("50 750 Td\n");

            for (String line : pages.get(i)) {

                stream.append("(")
                        .append(escapePDFText(line))
                        .append(") Tj\n");

                stream.append("0 -16 Td\n");
            }

            stream.append("ET\n");

            String content = stream.toString();
            int streamLength = content.getBytes(
                    StandardCharsets.US_ASCII
            ).length;

            String pageObject =
                    "<< /Type /Page "
                    + "/Parent 2 0 R "
                    + "/MediaBox [0 0 595 842] "
                    + "/Resources << /Font << /F1 3 0 R >> >> "
                    + "/Contents " + contentObjectId + " 0 R >>";

            addPDFObject(
                    pdf,
                    offsets,
                    pageObjectId,
                    pageObject
            );

            String contentObject =
                    "<< /Length " + streamLength + " >>\n"
                    + "stream\n"
                    + content
                    + "endstream";

            addPDFObject(
                    pdf,
                    offsets,
                    contentObjectId,
                    contentObject
            );
        }

        // Cross-reference table
        int xrefOffset = pdf.length();

        pdf.append("xref\n");
        pdf.append("0 ").append(totalObjects + 1).append("\n");
        pdf.append("0000000000 65535 f \n");

        for (int i = 1; i <= totalObjects; i++) {
            pdf.append(
                    String.format(
                            Locale.ROOT,
                            "%010d 00000 n \n",
                            offsets.get(i)
                    )
            );
        }

        pdf.append("trailer\n");
        pdf.append("<< /Size ")
                .append(totalObjects + 1)
                .append(" /Root 1 0 R >>\n");

        pdf.append("startxref\n");
        pdf.append(xrefOffset).append("\n");
        pdf.append("%%EOF");

        try (OutputStream output = new FileOutputStream(file)) {
            output.write(
                    pdf.toString().getBytes(StandardCharsets.US_ASCII)
            );
        }
    }

    private void addPDFObject(
            StringBuilder pdf,
            List<Integer> offsets,
            int objectId,
            String content) {

        offsets.add(pdf.length());

        pdf.append(objectId)
                .append(" 0 obj\n")
                .append(content)
                .append("\nendobj\n");
    }

    private String getHistory() {

        if (history.isEmpty()) {
            return "No conversation history available.";
        }

        StringBuilder result = new StringBuilder();
        result.append("CONVERSATION HISTORY\n\n");

        for (String entry : history) {
            result.append(entry).append("\n");
        }

        return result.toString();
    }

    private ArrayList<String> loadHistory() {

        ArrayList<String> savedHistory = new ArrayList<>();

        File file = new File(HISTORY_FILE);

        if (!file.exists()) {
            return savedHistory;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {
                savedHistory.add(line);
            }

        } catch (IOException ex) {
            System.out.println(
                    "Could not load history: " + ex.getMessage()
            );
        }

        return savedHistory;
    }

    private void saveHistory() {

        try (PrintWriter writer = new PrintWriter(
                new FileWriter(HISTORY_FILE))) {

            for (String entry : history) {
                writer.println(entry);
            }

        } catch (IOException ex) {
            System.out.println(
                    "Could not save history: " + ex.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new AIChatbotGUI());
    }
}
