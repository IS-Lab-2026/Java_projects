import java.util.UUID;

public class PaymentGatewayService {
    public static final String BANK_NAME = "NCBA Bank";
    public static final String NCBA_ACCOUNT = "2001161010016071";
    public static final double SUBSCRIPTION_FEE_RWF = 500.0;

    public static String dispatchPaymentPromptToPhone(String phone, String channel) {
        if (phone == null) {
            return null;
        }
        String digits = phone.replaceAll("\\D", "");
        if (digits.length() < 10) {
            return null;
        }
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        System.out.println("[PAYMENT PROMPT] Channel=" + channel + " Phone=" + digits + " Ref=ER-" + suffix);
        return "ER-" + suffix;
    }
}