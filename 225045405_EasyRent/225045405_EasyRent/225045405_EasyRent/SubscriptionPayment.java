import java.time.LocalDateTime;

public class SubscriptionPayment {
    private int id;
    private int userId;
    private double amountRwf;
    private String channel;
    private String payerPhone;
    private String referenceCode;
    private LocalDateTime paidAt;

    public SubscriptionPayment(
            int id,
            int userId,
            double amountRwf,
            String channel,
            String payerPhone,
            String referenceCode,
            LocalDateTime paidAt
    ) {
        this.id = id;
        this.userId = userId;
        this.amountRwf = amountRwf;
        this.channel = channel;
        this.payerPhone = payerPhone;
        this.referenceCode = referenceCode;
        this.paidAt = paidAt;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public double getAmountRwf() { return amountRwf; }
    public String getChannel() { return channel; }
    public String getPayerPhone() { return payerPhone; }
    public String getReferenceCode() { return referenceCode; }
    public LocalDateTime getPaidAt() { return paidAt; }
}