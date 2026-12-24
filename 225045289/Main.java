import controller.BudgetController;
import model.BudgetModel;
import view.BudgetView;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            BudgetModel model = new BudgetModel();
            BudgetView view = new BudgetView(model.getSelectedYear(), model.getSelectedMonth());
            new BudgetController(model, view);
            view.setVisible(true);
        });
    }
}
