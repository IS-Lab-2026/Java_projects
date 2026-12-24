
package com.librarysystem.controller;

import com.librarysystem.dao.UserDAO;
import com.librarysystem.model.User;
import org.mindrot.jbcrypt.BCrypt;

public class UserController {

    private UserDAO userdao = new UserDAO();

    public boolean register(String username, String password) {

        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return false;
        }

        username = username.trim();

        if (userdao.usernameExists(username)) {
            return false;
        }

        // Hash the password before saving it
        String hashedpassword = BCrypt.hashpw(
                password,
                BCrypt.gensalt()
        );

        User user = new User(
                0,
                username,
                hashedpassword,
                "Librarian"
        );

        return userdao.createUser(user);
    }

    public User login(String username, String password) {

        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return null;
        }

        User user = userdao.getUserByUsername(username.trim());

        if (user == null) {
            return null;
        }

        // Compare entered password with stored hash
        if (BCrypt.checkpw(password, user.getPassword())) {
            return user;
        }

        return null;
    }
   
    public boolean changePassword(int userid, String currentpassword,
        String newpassword) {

    User user = userdao.getUserById(userid);

    if (user == null) {
        return false;
    }

    // Verify the current password
    if (!BCrypt.checkpw(currentpassword, user.getPassword())) {
        return false;
    }

    // Hash the new password
    String hashedpassword = BCrypt.hashpw(
            newpassword,
            BCrypt.gensalt()
    );

    // Save the new password
    return userdao.updatePassword(userid, hashedpassword);
}
}
