import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

public class VerificationService {
    private static final boolean SILENT_MODE = true;
    private static final SecureRandom RNG = new SecureRandom();
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    private static final String SMTP_USER = System.getenv("EASYRENT_SMTP_USER");
    private static final String SMTP_PASS = System.getenv("EASYRENT_SMTP_APP_PASSWORD");

    private static final String AT_USERNAME = System.getenv("AT_USERNAME");
    private static final String AT_API_KEY = System.getenv("AT_API_KEY");
    private static final String AT_SENDER_ID = System.getenv("AT_SENDER_ID");

    public static String generateOtp() {
        return String.format("%06d", RNG.nextInt(1_000_000));
    }

    public static boolean sendEmailOtp(String email, String otp) {
        if (SMTP_USER == null || SMTP_USER.isBlank() || SMTP_PASS == null || SMTP_PASS.isBlank()) {
            if (!SILENT_MODE) {
                System.out.println("[EMAIL OTP - DEV FALLBACK] To: " + email + " | Code: " + otp + " (expires in 5 min)");
            }
            return false;
        }
        if (!SILENT_MODE) {
            System.out.println("[EMAIL OTP - MAIL JAR NOT IN Lib/] To: " + email + " | Code: " + otp);
        }
        return false;
    }

    public static boolean sendSmsOtp(String phone, String otp) {
        String normalizedPhone = normalizeRwandaPhone(phone);
        if (normalizedPhone == null) {
            if (!SILENT_MODE) {
                System.err.println("[SMS OTP ERROR] Invalid phone number: " + phone);
            }
            return false;
        }

        if (AT_USERNAME == null || AT_USERNAME.isBlank() || AT_API_KEY == null || AT_API_KEY.isBlank()) {
            if (!SILENT_MODE) {
                System.out.println("[SMS OTP - DEV FALLBACK] To: " + normalizedPhone + " | Code: " + otp + " (expires in 5 min)");
            }
            return false;
        }

        try {
            String text = "Your EasyRent verification code is " + otp + " (valid for 5 minutes).";
            StringBuilder form = new StringBuilder()
                .append("username=").append(encode(AT_USERNAME))
                .append("&to=").append(encode(normalizedPhone))
                .append("&message=").append(encode(text));
            if (AT_SENDER_ID != null && !AT_SENDER_ID.isBlank()) {
                form.append("&from=").append(encode(AT_SENDER_ID));
            }

            String endpoint = "sandbox".equalsIgnoreCase(AT_USERNAME)
                ? "https://api.sandbox.africastalking.com/version1/messaging"
                : "https://api.africastalking.com/version1/messaging";

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .header("Accept", "application/json")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("apiKey", AT_API_KEY)
                .POST(HttpRequest.BodyPublishers.ofString(form.toString()))
                .build();

            HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return true;
            }
            if (!SILENT_MODE) {
                System.err.println("[SMS OTP ERROR] HTTP " + response.statusCode() + ": " + response.body());
            }
            return false;
        } catch (Exception ex) {
            if (!SILENT_MODE) {
                System.err.println("[SMS OTP ERROR] " + ex.getMessage());
                System.out.println("[SMS OTP - FALLBACK] To: " + normalizedPhone + " | Code: " + otp);
            }
            return false;
        }
    }

    public static void sendPaymentReceipt(String email, String phone, String receiptMessage) {
        if (!SILENT_MODE) {
            System.out.println("[PAYMENT RECEIPT] Email=" + email + " | Phone=" + phone + " | " + receiptMessage);
        }
    }

    private static String normalizeRwandaPhone(String raw) {
        if (raw == null) return null;
        String digits = raw.replaceAll("\\D", "");
        if (digits.startsWith("250") && digits.length() == 12) return "+" + digits;
        if (digits.startsWith("0") && digits.length() == 10) return "+250" + digits.substring(1);
        if (raw.trim().startsWith("+") && digits.length() >= 10) return "+" + digits;
        return null;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}