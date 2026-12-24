package pos.model;

/** One sale entry (one purchase) in the sales log. */
public class Sale {
    private final String time;        // "yyyy-MM-dd HH:mm:ss"
    private final String productName;
    private final int quantity;
    private final int total;

    public Sale(String time, String productName, int quantity, int total) {
        this.time = time;
        this.productName = productName;
        this.quantity = quantity;
        this.total = total;
    }

    public String getTime()        { return time; }
    public String getProductName() { return productName; }
    public int getQuantity()       { return quantity; }
    public int getTotal()          { return total; }

    @Override
    public String toString() {
        return time + "  " + quantity + " x " + productName + " = " + total + " RWF";
    }
}
