package moviebookingsystem.controller;

import moviebookingsystem.dao.UserDAO;
import moviebookingsystem.model.User;

public class LoginController {

    private UserDAO userDAO;

    public LoginController() {
        userDAO = new UserDAO();
    }

    public User login(String email, String password) {
        return userDAO.loginUser(email, password);
    }
}
