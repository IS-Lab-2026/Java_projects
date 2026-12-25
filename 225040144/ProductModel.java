package marketbridge;

import java.util.ArrayList;
import java.util.List;

public class ProductModel {
    private final List<Product> products = new ArrayList<Product>();

    public void addProduct(Product product) {
        products.add(product);
    }

    public List<Product> getProducts() {
        return new ArrayList<Product>(products);
    }

    public List<Product> searchProducts(String keyword) {
        List<Product> matches = new ArrayList<Product>();
        String search = keyword.toLowerCase();

        for (Product product : products) {
            if (product.getName().toLowerCase().contains(search)
                    || product.getCategory().toLowerCase().contains(search)) {
                matches.add(product);
            }
        }
        return matches;
    }

    public void removeProduct(Product product) {
        products.remove(product);
    }
}
