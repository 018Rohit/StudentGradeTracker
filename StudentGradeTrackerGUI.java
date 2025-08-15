import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;

public class StudentGradeTrackerGUI extends JFrame {
    private final JTextField nameField;
    private final JTextField gradeField;
    private final JTextArea reportArea;
    private final ArrayList<Student> students;
    private final DecimalFormat df = new DecimalFormat("#.##");

    public StudentGradeTrackerGUI() {
        students = new ArrayList<>();

        setTitle("🎓 Student Grade Tracker");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ===== UI Colors =====
        Color bgColor = new Color(240, 248, 255);
        Color buttonColor = new Color(100, 149, 237);
        Color buttonText = Color.WHITE;

        getContentPane().setBackground(bgColor);
        setLayout(new BorderLayout(10, 10));

        // ===== Top Panel =====
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(bgColor);
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add Student"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.anchor = GridBagConstraints.WEST;

        JLabel nameLabel = new JLabel("Student Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel gradeLabel = new JLabel("Grade:");
        gradeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        nameField = new JTextField(16);
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        gradeField = new JTextField(8);
        gradeField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Add components
        gc.gridx = 0; gc.gridy = 0;
        inputPanel.add(nameLabel, gc);
        gc.gridx = 1; gc.gridy = 0;
        inputPanel.add(nameField, gc);

        gc.gridx = 0; gc.gridy = 1;
        inputPanel.add(gradeLabel, gc);
        gc.gridx = 1; gc.gridy = 1;
        inputPanel.add(gradeField, gc);

        // ===== Buttons =====
        JButton addButton = styledButton("Add Student", buttonColor, buttonText);
        JButton reportButton = styledButton("Generate Report", new Color(46, 139, 87), buttonText);
        JButton clearButton = styledButton("Clear All", new Color(220, 20, 60), buttonText);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setBackground(bgColor);
        btnRow.add(addButton);
        btnRow.add(reportButton);
        btnRow.add(clearButton);

        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 2;
        inputPanel.add(btnRow, gc);

        // ===== Center: Report Area =====
        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        reportArea.setBackground(new Color(255, 255, 240));
        reportArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(reportArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("📊 Summary Report"));

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // ===== Actions =====
        addButton.addActionListener(e -> addStudent());
        reportButton.addActionListener(e -> generateReport());
        clearButton.addActionListener(e -> clearAll());
    }

    private JButton styledButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return button;
    }

    private void addStudent() {
        String name = nameField.getText().trim();
        String gradeText = gradeField.getText().trim();

        if (name.isEmpty() || gradeText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both name and grade.", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double grade;
        try {
            grade = Double.parseDouble(gradeText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid grade. Please enter a valid number.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (grade < 0 || grade > 100) {
            JOptionPane.showMessageDialog(this, "Grade should be between 0 and 100.", "Out of Range", JOptionPane.WARNING_MESSAGE);
            return;
        }

        students.add(new Student(name, grade));
        JOptionPane.showMessageDialog(this, "✅ Student added successfully!");
        nameField.setText("");
        gradeField.setText("");
        nameField.requestFocus();
    }

    private void generateReport() {
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No student data available.", "Empty List", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder report = new StringBuilder();
        double total = 0;
        double highest = Double.NEGATIVE_INFINITY;
        double lowest = Double.POSITIVE_INFINITY;
        String highestName = "";
        String lowestName = "";

        report.append(String.format("%-25s %10s%n", "Student", "Grade"));
        report.append("-----------------------------------------------\n");

        for (Student s : students) {
            report.append(String.format("%-25s %10s%n", s.getName(), df.format(s.getGrade())));
            total += s.getGrade();

            if (s.getGrade() > highest) {
                highest = s.getGrade();
                highestName = s.getName();
            }
            if (s.getGrade() < lowest) {
                lowest = s.getGrade();
                lowestName = s.getName();
            }
        }

        double average = total / students.size();

        report.append("\n");
        report.append("Total Students : ").append(students.size()).append("\n");
        report.append("Average Grade  : ").append(df.format(average)).append("\n");
        report.append("Highest Grade  : ").append(df.format(highest)).append(" (").append(highestName).append(")\n");
        report.append("Lowest Grade   : ").append(df.format(lowest)).append(" (").append(lowestName).append(")\n");

        reportArea.setText(report.toString());
    }

    private void clearAll() {
        if (students.isEmpty()) {
            reportArea.setText("");
            nameField.setText("");
            gradeField.setText("");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "This will remove all students. Continue?", "Confirm Clear",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            students.clear();
            reportArea.setText("");
            nameField.setText("");
            gradeField.setText("");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentGradeTrackerGUI().setVisible(true));
    }
}
