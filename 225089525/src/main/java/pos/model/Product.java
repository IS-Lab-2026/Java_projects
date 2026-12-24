package pos.model;

/** A product sold in the shop, with its stock and sales totals. */
public class Product {
    private final String name;
    private final int price;   // price per unit (RWF)
    private int stock;         // units currently available
    private int unitsSold;     // total units sold so far

    public Product(String name, int price, int stock, int unitsSold) {
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.unitsSold = unitsSold;
    }

    public String getName()   { return name; }
    public int getPrice()     { return price; }
    public int getStock()     { return stock; }
    public int getUnitsSold() { return unitsSold; }
    public int getRevenue()   { return unitsSold * price; }

    /** Sells qty units. Returns false if there is not enough stock. */
    public boolean sell(int qty) {
        if (qty <= 0 || qty > stock) {
            return false;
        }
        stock -= qty;
        unitsSold += qty;
        return true;
    }

    public void restock(int qty) {
        if (qty > 0) {
            stock += qty;
        }
    }

}
