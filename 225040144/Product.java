
package marketbridge;
public class Product {
    private String name;
    private String category;
    private double price;
    private int quantity;
    private String sellerName;
    private String phone;

    public Product(String name, String category, double price, int quantity,
                   String sellerName, String phone) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.sellerName = sellerName;
        this.phone = phone;
    }

    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getSellerName() { return sellerName; }
    public String getPhone() { return phone; }
}


