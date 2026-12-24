package com.mycompany.studentgrademanager;

import com.mycompany.studentgrademanager.controller.LoginController;
import com.mycompany.studentgrademanager.view.LoginView;
import javax.swing.SwingUtilities;

public class StudentGradeManager {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginView view = new LoginView();
            new LoginController(view);
            view.setVisible(true);
        });
    }
}