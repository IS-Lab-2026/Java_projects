package rw.imizi;

import rw.imizi.controller.AppController;

public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> { rw.imizi.view.Theme.apply(); new AppController().start(); });
    }
}
