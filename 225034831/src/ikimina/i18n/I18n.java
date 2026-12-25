package ikimina.i18n;

import ikimina.model.Role;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Text lookup for the current language. A key missing in Kinyarwanda falls back to English,
 * and a key missing everywhere shows the key itself so the gap is easy to spot.
 */
public final class I18n {
    private static Lang current = Lang.EN;
    private static final List<Consumer<Lang>> listeners = new ArrayList<>();
    private static final Map<String, String> EN = toMap(Strings.EN);
    private static final Map<String, String> RW = toMap(Strings.RW);
    private static final Map<String, String> ERRORS = toMap(Strings.ERRORS_RW);

    private I18n() {}

    private static Map<String, String> toMap(String[][] pairs) {
        Map<String, String> m = new HashMap<>();
        for (String[] p : pairs) m.put(p[0], p[1]);
        return m;
    }

    public static Lang lang() { return current; }

    public static void set(Lang lang) {
        current = lang == null ? Lang.EN : lang;
        for (Consumer<Lang> l : listeners) l.accept(current);
    }

    /** Called every time the language is changed (used to remember the choice). */
    public static void onChange(Consumer<Lang> listener) { listeners.add(listener); }

    public static String t(String key) {
        String v = current == Lang.RW ? RW.get(key) : null;
        if (v == null) v = EN.get(key);
        return v == null ? key : v;
    }

    public static String t(String key, Object... args) { return String.format(t(key), args); }

    public static String month(int month) { return t("month." + month); }

    public static String role(Role role) { return t("role." + role.name().toLowerCase()); }

    /**
     * Translates a rule message thrown by the model or a controller (they are written in English).
     * Catalogue keys that end with a space are prefixes: the rest of the message, usually a number, is kept.
     */
    public static String error(String message) {
        if (message == null) return t("err.generic");
        if (current == Lang.EN) return message;
        String exact = ERRORS.get(message);
        if (exact != null) return exact;
        for (Map.Entry<String, String> e : ERRORS.entrySet()) {
            if (e.getKey().endsWith(" ") && message.startsWith(e.getKey())) {
                return e.getValue() + message.substring(e.getKey().length());
            }
        }
        return message;
    }

    /** Keys defined in English; the tests use this to check that Kinyarwanda is complete. */
    static Map<String, String> englishKeys() { return EN; }
    static Map<String, String> kinyarwandaKeys() { return RW; }

    public static boolean isComplete() {
        return RW.keySet().containsAll(EN.keySet()) && EN.keySet().containsAll(RW.keySet());
    }

    public static List<String> missingInKinyarwanda() {
        List<String> out = new ArrayList<>();
        for (String k : EN.keySet()) if (!RW.containsKey(k)) out.add(k);
        return out;
    }
}
