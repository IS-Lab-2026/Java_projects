/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author Gueest
 */
import dao.AuditDAO;
import dao.UserDAO;
import model.User;
public class AuthController {
    private final UserDAO userDAO = new UserDAO();
    private final AuditDAO auditDAO = new AuditDAO();

    public boolean hasAnyUsers() throws Exception {
        return userDAO.hasAnyUsers();
    }

    public User login(String username, String password) throws Exception {
        User u = userDAO.authenticate(username, password);
        if (u != null) auditDAO.log(u.getUsername(), "LOGIN", "Role: " + u.getRole());
        return u;
    }

    public boolean register(String username, String password, String role, String fullName, String facility) throws Exception {
        User u = new User();
        u.setUsername(username);
        u.setRole(role);
        u.setFullName(fullName);
        u.setFacilityName(facility);
        boolean ok = userDAO.register(u, password);
        if (ok) auditDAO.log(username, "REGISTER", "New user role=" + role);
        return ok;
    }
}
