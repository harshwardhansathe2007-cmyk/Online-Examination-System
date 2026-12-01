// Mini Project: Online Examination System
// Concepts: Inheritance, Polymorphism, Exception Handling and GUI (Swing)
import java.awt.*;
import java.util.Scanner;
import javax.swing.*;

// ---------------- Custom Exception ----------------
class InvalidAnswerException extends Exception {
    public InvalidAnswerException(String message) {
        super(message);
    }
}

// ---------------- Abstract Base Class ----------------
abstract class Question {
    protected String text;
    protected String correctAnswer;

    public Question(String text, String correctAnswer) {
        this.text = text;
        this.correctAnswer = correctAnswer;
    }

    public String getText() {
        return text;
    }

    // Common method: compare answer (ignores upper/lower case)
    public boolean checkAnswer(String answer) {
        return answer.equalsIgnoreCase(correctAnswer);
    }

    // Each question type overrides these methods (polymorphism)
    public abstract void display(int number);                       // console display
    public abstract void validate(String answer) throws InvalidAnswerException;
    public abstract String[] getOptions();                          // options for GUI
    public abstract String getOptionCode(int index);                // value of option i
}

// ---------------- MCQ Question (A, B, C, D) ----------------
class MCQQuestion extends Question {
    private final String[] options;

    public MCQQuestion(String text, String[] options, String correctAnswer) {
        super(text, correctAnswer);
        this.options = options;
    }

    @Override
    public void display(int number) {
        System.out.println(number + ". " + text);
        System.out.println("A. " + options[0]);
        System.out.println("B. " + options[1]);
        System.out.println("C. " + options[2]);
        System.out.println("D. " + options[3]);
    }

    @Override
    public void validate(String answer) throws InvalidAnswerException {
        if (!(answer.equalsIgnoreCase("A") || answer.equalsIgnoreCase("B")
                || answer.equalsIgnoreCase("C") || answer.equalsIgnoreCase("D"))) {
            throw new InvalidAnswerException("Invalid input! Enter A, B, C or D.");
        }
    }

    @Override
    public String[] getOptions() {
        return options;
    }

    @Override
    public String getOptionCode(int index) {
        String[] codes = {"A", "B", "C", "D"};
        return codes[index];
    }
}

// ---------------- True / False Question ----------------
class TrueFalseQuestion extends Question {

    public TrueFalseQuestion(String text, String correctAnswer) {
        super(text, correctAnswer);
    }

    @Override
    public void display(int number) {
        System.out.println(number + ". " + text);
    }

    @Override
    public void validate(String answer) throws InvalidAnswerException {
        if (!(answer.equalsIgnoreCase("True") || answer.equalsIgnoreCase("False"))) {
            throw new InvalidAnswerException("Invalid input! Enter True or False.");
        }
    }

    @Override
    public String[] getOptions() {
        return new String[] {"True", "False"};
    }

    @Override
    public String getOptionCode(int index) {
        return getOptions()[index];
    }
}

// ---------------- GUI Version (Swing) ----------------
class ExamGUI {
    static Question[] questions = OnlineExam.getQuestions();
    static int current = 0;
    static int score = 0;

    static JFrame frame = new JFrame("Online Examination System");
    static JLabel questionLabel = new JLabel();
    static JPanel optionPanel = new JPanel(new GridLayout(4, 1));
    static ButtonGroup group = new ButtonGroup();
    static JRadioButton[] buttons = new JRadioButton[4];
    static JButton nextButton = new JButton("Next");

    static void start() {
        frame.setSize(500, 300);
        frame.setLayout(new BorderLayout(10, 10));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("ONLINE EXAMINATION SYSTEM", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));

        for (int i = 0; i < 4; i++) {
            buttons[i] = new JRadioButton();
            group.add(buttons[i]);
            optionPanel.add(buttons[i]);
        }

        JPanel center = new JPanel(new BorderLayout());
        center.add(questionLabel, BorderLayout.NORTH);
        center.add(optionPanel, BorderLayout.CENTER);

        frame.add(title, BorderLayout.NORTH);
        frame.add(center, BorderLayout.CENTER);
        frame.add(nextButton, BorderLayout.SOUTH);

        nextButton.addActionListener(e -> submitAnswer());

        JOptionPane.showMessageDialog(null,
                "Instructions:\n1. Answer all questions.\n2. Each question carries 1 mark.\n3. Select an option before clicking Next.");

        showQuestion();
        frame.setVisible(true);
    }

    // Show current question and its options
    static void showQuestion() {
        Question q = questions[current];
        questionLabel.setText("  " + (current + 1) + ". " + q.getText());
        group.clearSelection();

        String[] options = q.getOptions();   // polymorphism: MCQ gives 4, True/False gives 2
        for (int i = 0; i < 4; i++) {
            if (i < options.length) {
                buttons[i].setText(options[i]);
                buttons[i].setVisible(true);
            } else {
                buttons[i].setVisible(false);
            }
        }

        if (current == questions.length - 1) {
            nextButton.setText("Submit");
        }
    }

    // Check selected answer and move to next question
    static void submitAnswer() {
        try {
            Question q = questions[current];
            String answer = "";
            for (int i = 0; i < q.getOptions().length; i++) {
                if (buttons[i].isSelected()) {
                    answer = q.getOptionCode(i);
                }
            }

            if (answer.isEmpty()) {
                throw new InvalidAnswerException("Please select an answer!");
            }
            q.validate(answer);

            if (q.checkAnswer(answer)) {
                score++;
            }

            current++;
            if (current < questions.length) {
                showQuestion();
            } else {
                JOptionPane.showMessageDialog(frame,
                        "===== EXAM RESULT =====\nTotal Questions: " + questions.length
                        + "\nYour Score: " + score
                        + "\nTotal Marks: " + questions.length);
                System.exit(0);
            }
        } catch (InvalidAnswerException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage());
        }
    }
}

// ---------------- Main Class ----------------
public class OnlineExam {

    // Question bank shared by console and GUI versions
    static Question[] getQuestions() {
        Question[] q = new Question[4];
        q[0] = new MCQQuestion("Which language is used for Java programming?",
                new String[] {"Java", "Python", "C++", "HTML"}, "A");
        q[1] = new TrueFalseQuestion("Java supports inheritance.", "True");
        q[2] = new MCQQuestion("Which language is mainly used to create web pages?",
                new String[] {"Java", "Python", "C++", "HTML"}, "D");
        q[3] = new TrueFalseQuestion("Java is platform independent.", "True");
        return q;
    }

    // Console version of the test
    static void startConsole(Scanner sc) {
        Question[] questions = getQuestions();
        int score = 0;

        System.out.println("Instructions:");
        System.out.println("1. Answer all questions.");
        System.out.println("2. Each question carries 1 mark.");
        System.out.println("3. Enter valid answers only.");

        for (int i = 0; i < questions.length; i++) {
            Question q = questions[i];       // parent reference -> child object
            q.display(i + 1);                // polymorphism: correct display() is called

            String answer;
            while (true) {
                System.out.print("Enter your answer: ");
                answer = sc.nextLine().trim();
                try {
                    q.validate(answer);      // throws exception for invalid input
                    break;
                } catch (InvalidAnswerException e) {
                    System.out.println(e.getMessage());
                }
            }

            if (q.checkAnswer(answer)) {
                System.out.println("Correct Answer!");
                score++;
            } else {
                System.out.println("Wrong Answer!");
            }
            System.out.println();
        }

        System.out.println("===== EXAM RESULT =====");
        System.out.println("Total Questions: " + questions.length);
        System.out.println("Your Score: " + score);
        System.out.println("Total Marks: " + questions.length);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("===== ONLINE EXAMINATION SYSTEM =====");
        System.out.println("1. Console Test");
        System.out.println("2. GUI Test");
        System.out.print("Enter your choice: ");
        String choice = sc.nextLine().trim();

        switch (choice) {
            case "1" -> startConsole(sc);
            case "2" -> {
                System.out.println("Opening GUI window...");
                ExamGUI.start();
            }
            default -> System.out.println("Invalid choice!");
        }
    }
}
