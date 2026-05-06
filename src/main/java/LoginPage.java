import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class LoginPage extends JFrame {
    private JTextField userField;
    private JPasswordField passField;
    private JButton loginButton;
    private List<User> users;

    public LoginPage(){
        users = User.loadData(ResourceManager.getUserDataPath());
        initFrame();
    }

    private void initFrame() {
        setTitle("Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000,600);
        setLocationRelativeTo(null);

        JLabel user_label = new JLabel("Username:");
        JLabel pass_label = new JLabel("Password:");
        userField = new JTextField(10);
        passField = new JPasswordField(10);

        loginButton = new JButton("Log In");

        JPanel jPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        jPanel.add(user_label);
        jPanel.add(userField);
        jPanel.add(pass_label);
        jPanel.add(passField);
        jPanel.add(loginButton);

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = userField.getText();
                String password = new String(passField.getPassword());
                User user = userAuth(username, password);

                if (user != null) {
                    System.out.println("Login successful!");
                    System.out.println(user.getUsername() + " (" + user.getRole() + ")");
                    System.out.println("Last login: " + user.getLastLogin());

                    user.logout();
                    System.out.println("Last logout: " + user.getLastLogout());

                    roleNavigator(user);
                } else {
                    System.out.println("Invalid");
                    JOptionPane.showMessageDialog(LoginPage.this, "Invalid username or password");
                }
            }
        });
        setLayout(new BorderLayout(10, 10));
        add(jPanel, BorderLayout.CENTER);
    }

    private User userAuth(String username, String password){
        // goes through all users to find same creds
        for (User user : users) {
            if (user.login(username, password)) {
                return user;
            }
        }
        return null;
    }

    private void roleNavigator(User user){
        this.dispose();
        String role = user.getRole();
        if(role.equals("Admin")){
            new CourseAdminPage(user).setVisible(true);
        } else if (role.equals("AcademicOfficer")){
            new AcademicOfficerPage(user).setVisible(true);
        } else {
            System.out.println("Error: Role not found");
        }
    }
}
