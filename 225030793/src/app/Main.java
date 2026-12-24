/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

/**
 *
 * @author Gueest
 */
import controller.CommuteController;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import model.CommuteRepository;
import model.CsvCommuteManager;
import model.JdbcCommuteManager;
import view.ModernCommuteFrame;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
           CommuteRepository repo;
            try {
                repo = new JdbcCommuteManager(
                        "jdbc:mysql://localhost:3306/transitfare_db?useSSL=false&serverTimezone=UTC",
                        "root",
                        "Gylainne@1"
                );
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "MySQL not reachable. Switching to local CSV storage.\n" + ex.getMessage(),
                        "Database Fallback",
                        JOptionPane.WARNING_MESSAGE
                );
                repo = new CsvCommuteManager();
                System.out.println("Storage active: " + repo.getClass().getSimpleName());
            }

            ModernCommuteFrame frame = new ModernCommuteFrame();
            new CommuteController(frame, repo);
            frame.showCard("home");
            frame.setVisible(true);
        }); 
        }
           
    
}