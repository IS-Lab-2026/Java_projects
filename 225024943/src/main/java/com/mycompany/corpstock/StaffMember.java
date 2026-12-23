package com.mycompany.corpstock;

public class StaffMember {
    private final int id;
    private final String firmId;
    private final String fullName;
    private final String email;
    private final String role;
    private final String status;
    private final String password;
    private final boolean mustChangePassword;

    public StaffMember(int id, String firmId, String fullName, String email, String role, String status) {
        this(id, firmId, fullName, email, role, status, "", false);
    }

    public StaffMember(int id, String firmId, String fullName, String email, String role, String status, String password) {
        this(id, firmId, fullName, email, role, status, password, false);
    }

    public StaffMember(int id, String firmId, String fullName, String email, String role, String status, String password, boolean mustChangePassword) {
        this.id = id;
        this.firmId = firmId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.status = status;
        this.password = password;
        this.mustChangePassword = mustChangePassword;
    }

    public int getId() {
        return id;
    }

    public String getFirmId() {
        return firmId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getStatus() {
        return status;
    }

    public String getPassword() {
        return password;
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }
}