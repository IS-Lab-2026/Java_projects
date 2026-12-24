package pharmacy;

public record Medicine(int id, String name, int price, int stock) {
    public long total(int quantity) {
        if (quantity < 1 || quantity > stock) {
            throw new IllegalArgumentException("Available stock: " + stock + ". Enter a quantity from 1 to " + stock + ".");
        }
        return (long) price * quantity;
    }

    @Override public String toString() { return name; }
}
