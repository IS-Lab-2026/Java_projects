
package marketbridge;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            UserModel userModel = new UserModel();

            ProductModel productModel = new ProductModel();

            // Sample product
            productModel.addProduct(
                new Product(
                    "Beans",
                    "Agriculture",
                    1500,
                    20,
                    "Aline",
                    "0780000000"
                )
            );

            // Open login screen
            LoginView loginView = new LoginView();

            new LoginController(
                loginView,
                userModel,
                productModel
            );

            loginView.setVisible(true);
        });
    }
}
