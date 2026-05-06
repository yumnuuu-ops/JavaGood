import javax.swing.*;
import java.awt.*;

public class CourseAdminPage extends JFrame {
    private User user;

    public CourseAdminPage(User user){
        this.user = user;
        initFrame();
    }

    private void initFrame(){
        setTitle("Course Admin Page");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        JPanel jPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        JButton logoutBtn = new JButton("Logout");
        jPanel.add(logoutBtn);

        JButton userManageBtn = new JButton("User Management");
        userManageBtn.addActionListener(e -> {
            this.dispose();
            new UserManagementPage(user).setVisible(true);
        });
        jPanel.add(userManageBtn);


        logoutBtn.addActionListener(e -> logout());


        //button for accessing the student eligibilitypage
        JButton eligiBtn = new JButton("Check Student Eligibility");
        eligiBtn.addActionListener(e -> {
            this.dispose();
            new StudentEligibilityPage(user).setVisible(true);
                });
        jPanel.add(eligiBtn);

        JButton courseRecoBtn = new JButton("Student Course Recovery");
        courseRecoBtn.addActionListener(e -> {
            this.dispose();
            new CourseRecoveryPage(user).setVisible(true);
        });
        jPanel.add(courseRecoBtn);

        logoutBtn.addActionListener(e -> logout());


        add(jPanel, BorderLayout.CENTER);

    }


    private void logout() {
        this.dispose();
        new LoginPage().setVisible(true);
    }
}
