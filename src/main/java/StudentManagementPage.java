import javax.swing.*;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class StudentManagementPage extends JFrame {
    private User user;
    private List<Student> students;
    private JPanel studentPanel;

    public StudentManagementPage(User user) {
        this.user = user;
        this.students = Student.loadData("JavaGood/src/main/data/student_information_test.txt");
        initFrame();
    }

    private void initFrame() {
        setTitle("Student Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));

        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel headerLabel = new JLabel("Student Management", JLabel.CENTER);

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> goBack());
        JButton addBtn = new JButton("Add Student");
        addBtn.addActionListener(e -> addStudentDialog());

        buttonPanel.add(addBtn);
        headerPanel.add(headerLabel, BorderLayout.CENTER);
        headerPanel.add(backBtn, BorderLayout.WEST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(addBtn, BorderLayout.SOUTH);

        studentPanel = new JPanel();
        studentPanel.setLayout(new BoxLayout(studentPanel, BoxLayout.Y_AXIS));
        loadStudentList();

        JScrollPane scrollPane = new JScrollPane(studentPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void loadStudentList() {
        studentPanel.removeAll();

        for (Student student : students) {
            JPanel studentBox = createBox(student);
            studentPanel.add(studentBox);
            studentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        studentPanel.revalidate();
        studentPanel.repaint();
    }

    private JPanel createBox(Student student) {
        JPanel box = new JPanel(new GridLayout(5, 2, 5, 5));
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        box.setBackground(Color.WHITE);
        box.setCursor(new Cursor(Cursor.HAND_CURSOR));

        box.add(new JLabel("Student ID:"));
        box.add(new JLabel(student.getStudentID()));

        box.add(new JLabel("Name:"));
        box.add(new JLabel(student.getFirstName() + " " + student.getLastName()));

        box.add(new JLabel("Major:"));
        box.add(new JLabel(student.getMajor()));

        box.add(new JLabel("Year:"));
        box.add(new JLabel(student.getYear()));

        box.add(new JLabel("Email:"));
        box.add(new JLabel(student.getEmail()));

        return box;
    }

    private void addStudentDialog(){
        JDialog dialog = new JDialog(this, "Add Student", true);
        dialog.setSize(450, 450);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setLocationRelativeTo(this);

        JPanel jPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        jPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JPanel btnPanel = new JPanel();
        JButton addbtn = new JButton("Add");
        String[] majors = {"Computer Science", "Engineering", "Mathematics", "Literature", "Philosophy", "Biology"};
        String[] years = {"Freshman", "Sophomore", "Junior", "Senior"};

        JTextField idField = new JTextField();
        JTextField firstNameField = new JTextField();
        JTextField lastNameField = new JTextField();
        JTextField emailField = new JTextField();
        JComboBox<String> majorDropdown = new JComboBox<>(majors);
        JComboBox<String> yearDropdown = new JComboBox<>(years);


        jPanel.add(new JLabel("Student ID:"));
        jPanel.add(idField);
        jPanel.add(new JLabel("First Name:"));
        jPanel.add(firstNameField);
        jPanel.add(new JLabel("Last Name:"));
        jPanel.add(lastNameField);
        jPanel.add(new JLabel("Major:"));
        jPanel.add(majorDropdown);
        jPanel.add(new JLabel("Year:"));
        jPanel.add(yearDropdown);
        jPanel.add(new JLabel("Email:"));
        jPanel.add(emailField);

        addbtn.addActionListener(e -> {
            String id = idField.getText();
            String firstName = firstNameField.getText();
            String lastName = lastNameField.getText();
            String major = majorDropdown.getSelectedItem().toString();
            String year = yearDropdown.getSelectedItem().toString();
            String email = emailField.getText();

            if (id.isEmpty() || firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fill up all the fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Student newStudent = new Student(id, firstName, lastName, "", year, email); // new Major(major)
            addStudent(newStudent);
            dialog.dispose();
            loadStudentList();
        });

        btnPanel.add(addbtn);

        dialog.add(jPanel, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void addStudent(Student student) {
        try {
            String newStudent = student.getStudentID() + "\t" + student.getFirstName() + "\t" + student.getLastName() + "\t" + student.getMajor() + "\t" + student.getYear() + "\t" + student.getEmail();
            BufferedWriter writer = new BufferedWriter(new FileWriter("JavaGood/src/main/data/student_information_test.txt", true));
            writer.newLine();
            writer.write(newStudent);
            writer.close();

            students = Student.loadData("JavaGood/src/main/data/student_information_test.txt");
            loadStudentList();
            JOptionPane.showMessageDialog(this, "Successfully added new student");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void goBack() {
        this.dispose();
        //new AcademicOfficerPage(student).setVisible(true);
    }
}