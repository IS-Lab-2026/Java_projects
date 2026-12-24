package moviebookingsystem.controller;

import moviebookingsystem.dao.UserDAO;
import moviebookingsystem.model.User;

public class RegistrationController {

    private UserDAO userDAO;

    public RegistrationController() {
        userDAO = new UserDAO();
    }

    public boolean register(User user) {
        return userDAO.registerUser(user);
    }
}