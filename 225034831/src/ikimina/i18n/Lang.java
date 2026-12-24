package ikimina.i18n;

/** Languages the screens and reports can be shown in. */
public enum Lang {
    EN("English"), RW("Kinyarwanda");

    public final String displayName;

    Lang(String displayName) { this.displayName = displayName; }

    @Override public String toString() { return displayName; }

    public static Lang fromCode(String code) {
        for (Lang l : values()) if (l.name().equalsIgnoreCase(code == null ? "" : code.trim())) return l;
        return EN;
    }
}
