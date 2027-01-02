package rw.medicarex;

/** Roles used by the academic prototype's role-aware desktop interface. */
public enum UserRole {
    ADMIN("System administrator", true, true, true),
    CLINICIAN("Clinician", true, true, false),
    CAREGIVER("Caregiver", false, true, true),
    PATIENT("Patient", false, false, false);

    private final String displayName;
    private final boolean medication;
    private final boolean schedules;
    private final boolean stock;

    UserRole(String displayName, boolean medication, boolean schedules, boolean stock) {
        this.displayName = displayName;
        this.medication = medication;
        this.schedules = schedules;
        this.stock = stock;
    }

    public String getDisplayName() { return displayName; }
    public boolean canManageMedication() { return medication; }
    public boolean canManageSchedules() { return schedules; }
    public boolean canManageStock() { return stock; }
}
