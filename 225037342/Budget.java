package personalexpensetracker.model;
import java.io.Serializable;

public class Budget implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String category, month;
    private final double limit;
    public Budget(String category, String month, double limit) {
        this.category = category; this.month = month; this.limit = limit;
    }
    public String getCategory() { return category; }
    public String getMonth() { return month; }
    public double getLimit() { return limit; }
}
