import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

public abstract class User {
    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private String email;
    private String role;
    private Date lastLogin;
    private Date lastLogout;
    private static User currentUser = null;
    private static final String userfile = ResourceManager.getUserDataPath();

    public User(String username, String password, String firstName, String lastName, String email, String role, Date lastLogin, Date lastLogout){
        this.username = username;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.role = role;
        this.lastLogin = lastLogin;
        this.lastLogout = lastLogout;
    }

    public String getUsername() { return username; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public Date getLastLogin() { return lastLogin; }
    public Date getLastLogout() { return lastLogout; }
    public static User getCurrentUser() { return currentUser; }

    public boolean login(String username, String password) {
        if (this.username.equals(username) && this.password.equals(password)) {
            lastLogin = new Date();
            currentUser = this;
            timestampLog(lastLogin, "login");
            updateUserFile();
            return true;
        }
        return false;
    }

    public void logout() {
        if (currentUser != null) {
            lastLogout = new Date();
            timestampLog(lastLogout, "logout");
            updateUserFile();
            currentUser = null;
        }
    }

    public static List<User> loadData(String filePath) {
        List<User> users = new ArrayList<>();
        File file = new File(filePath);
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] value = line.split("\\s+");

                String username = value[0];
                String password = value[1];
                String firstName = value[2];
                String lastName = value[3];
                String email = value[4];
                String role = value[5];

                Date lastLogin = null;
                Date lastLogout = null;

                if (role.equals("Admin")) {
                    users.add(new Admin(username, password, firstName, lastName, email, role, lastLogin, lastLogout));
                } else if (role.equals("AcademicOfficer")) {
                    users.add(new AcademicOfficer(username, password, firstName, lastName, email, role, lastLogin, lastLogout));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return users;
    }

    public void updateUserFile() {
        List<User> users = loadData(userfile);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        boolean check = false;
        for (User user : users){
            if (user.getUsername().equals(this.username)){
                user.password = this.password;
                user.lastLogin = this.lastLogin;
                user.lastLogout = this.lastLogout;
                check = true;
                break;
            }
        }
    }

    public void resetPass(String new_password) {

    }

    private void timestampLog(Date timestamp, String value) {

    }
}
