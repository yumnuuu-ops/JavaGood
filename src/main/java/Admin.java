import java.util.Date;

public class Admin extends User {
    public Admin(String username, String password, String firstName, String lastname, String email, String role, Date lastLogin, Date lastLogout) {
        super(username, password, firstName, lastname, email, role, lastLogin, lastLogout);
    }

    public void addUser() {
    }

    public void updateUser() {
    }

    public void deactivateUser() {
    }
}

