package com.mycompany.corpstock;

public class FirmAccount {
    private final String firmId;
    private final String companyName;
    private final String businessType;
    private final String role;
    private final String email;
    private final String password;

    public FirmAccount(String firmId, String companyName, String roleOrBusinessType, String email, String password) {
        this.firmId = firmId;
        this.companyName = companyName;
        this.businessType = roleOrBusinessType;
        this.role = roleOrBusinessType;
        this.email = email;
        this.password = password;
    }

    public FirmAccount(String firmId, String companyName, String businessType, String role, String email, String password) {
        this.firmId = firmId;
        this.companyName = companyName;
        this.businessType = businessType;
        this.role = (role == null || role.trim().isEmpty()) ? businessType : role;
        this.email = email;
        this.password = password;
    }

    public String getFirmId() {
        return firmId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getBusinessType() {
        return businessType;
    }

    public String getRole() {
        return role;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}