package smartmarkettracker;

import com.kigalimarket.controller.AdminController;
import com.kigalimarket.controller.LoginController;
import com.kigalimarket.controller.ShopperController;
import com.kigalimarket.dao.DatabaseConnection;
import com.kigalimarket.dao.MarketDAO;
import com.kigalimarket.dao.PriceRecordDAO;
import com.kigalimarket.dao.ProductDAO;
import com.kigalimarket.dao.UserDAO;
import com.kigalimarket.model.User;
import com.kigalimarket.util.UiTheme;
import com.kigalimarket.view.AdminDashboardView;
import com.kigalimarket.view.LoginView;
import com.kigalimarket.view.ShopperDashboardView;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class SmartMarketTracker {

    public static void main(String[] args) {
        UiTheme.applyLookAndFeel();

        try {
            DatabaseConnection.initializeDatabase();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Failed to initialize SQLite database:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        SwingUtilities.invokeLater(SmartMarketTracker::showLoginScreen);
    }

    public static void showLoginScreen() {
        LoginView loginView = new LoginView();
        UserDAO userDAO = new UserDAO();
        new LoginController(loginView, userDAO, SmartMarketTracker::openDashboardForUser);
        loginView.setVisible(true);
    }

    private static void openDashboardForUser(User user) {
        MarketDAO marketDAO = new MarketDAO();
        ProductDAO productDAO = new ProductDAO();
        PriceRecordDAO priceRecordDAO = new PriceRecordDAO();

        if (user.isAdmin()) {
            AdminDashboardView adminView = new AdminDashboardView(user);
            new AdminController(
                    adminView,
                    marketDAO,
                    productDAO,
                    priceRecordDAO,
                    SmartMarketTracker::showLoginScreen
            );
            adminView.setVisible(true);
        } else {
            ShopperDashboardView shopperView = new ShopperDashboardView(user);
            new ShopperController(
                    shopperView,
                    marketDAO,
                    productDAO,
                    priceRecordDAO,
                    SmartMarketTracker::showLoginScreen
            );
            shopperView.setVisible(true);
        }
    }
}