public class User {
    private int id;
    private String fullName;
    private String email;
    private String phone;
    private String password;
    private boolean subscribed;

    private boolean emailVerified;
    private boolean phoneVerified;
    private String emailOtp;
    private String phoneOtp;
    private long otpExpiresAtMillis;

    public User(int id, String fullName, String email, String phone, String password) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.subscribed = false;
        this.emailVerified = false;
        this.phoneVerified = false;
    }

    public int getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPassword() { return password; }
    public boolean isSubscribed() { return subscribed; }
    public void setSubscribed(boolean subscribed) { this.subscribed = subscribed; }

    public boolean isEmailVerified() { return emailVerified; }
    public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }

    public boolean isPhoneVerified() { return phoneVerified; }
    public void setPhoneVerified(boolean phoneVerified) { this.phoneVerified = phoneVerified; }

    public boolean isFullyVerified() { return emailVerified && phoneVerified; }

    public void setOtps(String emailOtp, String phoneOtp, long ttlMillis) {
        this.emailOtp = emailOtp;
        this.phoneOtp = phoneOtp;
        this.otpExpiresAtMillis = System.currentTimeMillis() + ttlMillis;
    }

    public boolean isOtpExpired() {
        return System.currentTimeMillis() > otpExpiresAtMillis;
    }

    public String getEmailOtp() { return emailOtp; }
    public String getPhoneOtp() { return phoneOtp; }

    public void clearOtps() {
        this.emailOtp = null;
        this.phoneOtp = null;
        this.otpExpiresAtMillis = 0L;
    }
}