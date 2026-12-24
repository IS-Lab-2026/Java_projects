
package marketbridge;

public class User {

    private String fullName;
    private String username;
    private String password;
    private String role;

    public User(String fullName, String username,
                String password, String role) {

        this.fullName = fullName;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }
}



