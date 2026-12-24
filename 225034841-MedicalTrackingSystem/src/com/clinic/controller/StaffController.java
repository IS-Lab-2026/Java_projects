package com.clinic.controller;

import com.clinic.dao.AuditDAO;
import com.clinic.dao.UserDAO;
import com.clinic.model.User;
import com.clinic.view.StaffPanel;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.Timer;

public class StaffController {

    private final StaffPanel view;
    private final User currentUser;
    private final UserDAO userDAO = new UserDAO();
    private final AuditDAO auditDAO = new AuditDAO();

    public StaffController(StaffPanel view, User currentUser) {
        this.view = view;
        this.currentUser = currentUser;
        initController();
    }

    private void initController() {
        loadUsers();
        loadAuditLogs();

        view.addCreateListener(e -> addUser());
        view.addUpdateListener(e -> updateUser());
        view.addResetPasswordListener(e -> resetPassword());
        view.addDeleteListener(e -> deleteUser());
        view.addClearListener(e -> view.clearForm());

        view.addUserSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !view.isAutoRefreshing()) {
                view.populateFormFromSelectedRow();
            }
        });

        view.addAuditSearchListener(e -> loadAuditLogs());
        view.addAuditRefreshListener(e -> loadAuditLogs());

        // Auto-sync every 5 seconds when visible
        new Timer(5000, e -> {
            if (view.isShowing()) {
                loadUsers();
                loadAuditLogs();
            }
        }).start();
    }

    private void loadUsers() {
        List<User> users = userDAO.getAllUsers();
        view.displayUsers(users, view.getSelectedUserId());
    }

    private void loadAuditLogs() {
        List<Object[]> logs = auditDAO.getAuditLogs(view.getAuditKeyword());
        view.displayAuditLogs(logs);
    }

    private void addUser() {
        String name = view.getFullName();
        String username = view.getUsername();
        String password = view.getPassword();

        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            view.showInfo("Full Name, Username, and Password are required.");
            return;
        }

        User u = new User();
        u.setFullName(name);
        u.setUsername(username);
        u.setPasswordHash(password);
        u.setRole(view.getSelectedRole());

        if (userDAO.addUser(u)) {
            AuditDAO.log(currentUser.getUserId(), "CREATED_STAFF_USER", username + " (" + u.getRole() + ")");
            view.showInfo("Staff account created!");
            view.clearForm();
            loadUsers();
            loadAuditLogs();
        } else {
            view.showError("Failed to create user (username may already exist).");
        }
    }

    private void updateUser() {
        int userId = view.getSelectedUserId();
        if (userId <= 0) {
            view.showInfo("Please select a staff member from the table first.");
            return;
        }

        String name = view.getFullName();
        String role = view.getSelectedRole();
        if (name.isEmpty()) {
            view.showInfo("Full Name cannot be empty.");
            return;
        }

        if (userId == currentUser.getUserId() && !"ADMIN".equalsIgnoreCase(role)) {
            view.showError("You cannot remove your own ADMIN role while logged in.");
            return;
        }

        if (userDAO.updateUser(userId, name, role)) {
            AuditDAO.log(currentUser.getUserId(), "UPDATED_STAFF_USER", view.getUsername() + " -> " + role);
            view.showInfo("Staff details updated!");
            loadUsers();
            loadAuditLogs();
        } else {
            view.showError("Failed to update staff member.");
        }
    }

    private void resetPassword() {
        int userId = view.getSelectedUserId();
        if (userId <= 0) {
            view.showInfo("Please select a staff member from the table first.");
            return;
        }

        String newPass = view.getPassword();
        if (newPass.isEmpty()) {
            JPasswordField pf = new JPasswordField();
            int ok = JOptionPane.showConfirmDialog(
                view,
                pf,
                "Enter New Password for " + view.getUsername(),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );
            if (ok != JOptionPane.OK_OPTION) {
                return;
            }
            newPass = new String(pf.getPassword());
        }

        if (newPass.trim().isEmpty()) {
            view.showInfo("Password cannot be empty.");
            return;
        }

        if (userDAO.resetPassword(userId, newPass)) {
            AuditDAO.log(currentUser.getUserId(), "RESET_STAFF_PASSWORD", view.getUsername());
            view.showInfo("Password reset successfully for " + view.getUsername() + "!");
            view.clearForm();
            loadAuditLogs();
        } else {
            view.showError("Failed to reset password.");
        }
    }

    private void deleteUser() {
        int userId = view.getSelectedUserId();
        if (userId <= 0) {
            view.showInfo("Please select a staff member from the table first.");
            return;
        }

        if (userId == currentUser.getUserId()) {
            view.showError("You cannot delete your own currently logged-in account.");
            return;
        }

        if (!view.confirmAction("Are you sure you want to delete staff user '" + view.getUsername() + "'?")) {
            return;
        }

        if (userDAO.deleteUser(userId)) {
            AuditDAO.log(currentUser.getUserId(), "DELETED_STAFF_USER", view.getUsername());
            view.showInfo("Staff account deleted.");
            view.clearForm();
            loadUsers();
            loadAuditLogs();
        } else {
            view.showError("Cannot delete this staff member because they have linked visit, treatment, or billing records.");
        }
    }
}