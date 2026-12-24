package com.mycompany.umutungolandtracker;

import com.mycompany.umutungolandtracker.controller.LandTrackerController;
import com.mycompany.umutungolandtracker.dao.LandDAO;
import com.mycompany.umutungolandtracker.view.LandTrackerFrame;
import javax.swing.SwingUtilities;

public class UmutungoLandTracker {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LandTrackerFrame frame = new LandTrackerFrame();
            LandDAO dao = new LandDAO();
            new LandTrackerController(dao, frame);
            frame.setVisible(true);
        });
    }
}
