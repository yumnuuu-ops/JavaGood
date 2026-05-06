import javax.swing.*;
import java.awt.*;

public class AcademicOfficerPage extends JFrame{
    private User user;

    public AcademicOfficerPage(User user) {
        this.user = user;
        initFrame();
    }

    private void initFrame(){
        setTitle("Academic Officer Page");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        //Main Panel with grid
        JPanel jPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        //Logout Button
        JButton logoutBtn = new JButton("Logout");
        jPanel.add(logoutBtn);
        logoutBtn.addActionListener(e -> logout());

        //Student Management
        JButton studentManageBtn = new JButton("Student Management");
        studentManageBtn.addActionListener(e -> {
            this.dispose();
            new StudentManagementPage(user).setVisible(true);
        });
        jPanel.add(studentManageBtn);

        //Go to Academic Performance Reporting Page
        JButton aprPageBtn = new JButton("Academic Performance Reporting");
        jPanel.add(aprPageBtn);
        aprPageBtn.addActionListener(e -> {
            this.dispose();
            new PerformanceReportPage(user).setVisible(true);
        });

        //adding Main Panel to Screen
        add(jPanel, BorderLayout.CENTER);
    }

    private void logout() {
        this.dispose();
        new LoginPage().setVisible(true);
    }
}
