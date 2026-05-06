import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class UserManagementPage extends JFrame {
    private User user;
    private List<Student> students;
    private JPanel studentPanel;

    public UserManagementPage(User user){
        this.user = user;
        this.students = Student.loadData(ResourceManager.getStudentDataPath());
        initFrame();
    }

    private void initFrame() {
        setTitle("User Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel headerLabel = new JLabel("User Management", JLabel.CENTER);
        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> goBack());

        headerPanel.add(headerLabel, BorderLayout.CENTER);
        headerPanel.add(backBtn, BorderLayout.WEST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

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
            JPanel studentBox = createStudentBox(student);
            studentPanel.add(studentBox);
            studentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        studentPanel.revalidate();
        studentPanel.repaint();
    }

    private JPanel createStudentBox(Student student) {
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

    private void goBack() {
        this.dispose();
        String role = user.getRole();

        if (role.equals("Admin")) {
            new CourseAdminPage(user).setVisible(true);
        } else if (role.equals("AcademicOfficer")) {
            new AcademicOfficerPage(user).setVisible(true);
        }
    }
}
