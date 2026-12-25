
package marketbridge;

import java.util.ArrayList;

public class UserModel {

    private ArrayList<User> users = new ArrayList<>();

    public UserModel() {

        // Default administrator account
        users.add(new User(
            "System Administrator",
            "admin",
            "admin123",
            "ADMIN"
        ));
    }

    public boolean registerUser(User user) {

        for (User existingUser : users) {

            if (existingUser.getUsername()
                    .equalsIgnoreCase(user.getUsername())) {

                return false;
            }
        }

        users.add(user);
        return true;
    }

    public User loginUser(String username, String password,
                          String role) {

        for (User user : users) {

            if (user.getUsername().equalsIgnoreCase(username)
                && user.getPassword().equals(password)
                && user.getRole().equals(role)) {

                return user;
            }
        }

        return null;
    }
}

