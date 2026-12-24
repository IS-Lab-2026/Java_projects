import java.util.prefs.Preferences;

public class CredentialStore {
    private static final Preferences PREFS = Preferences.userNodeForPackage(CredentialStore.class);
    private static final String KEY_REMEMBER = "remember_me";
    private static final String KEY_EMAIL = "saved_email";

    public static void save(String email, boolean rememberMe) {
        PREFS.putBoolean(KEY_REMEMBER, rememberMe);
        if (rememberMe && email != null && !email.trim().isEmpty()) {
            PREFS.put(KEY_EMAIL, email.trim());
        } else {
            PREFS.remove(KEY_EMAIL);
        }
    }

    public static boolean isRememberMeEnabled() {
        return PREFS.getBoolean(KEY_REMEMBER, false);
    }

    public static String getSavedEmail() {
        return PREFS.get(KEY_EMAIL, "");
    }

    public static void clear() {
        PREFS.remove(KEY_REMEMBER);
        PREFS.remove(KEY_EMAIL);
    }
}