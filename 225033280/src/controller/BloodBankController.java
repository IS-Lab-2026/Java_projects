/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author Gueest
 */
import dao.*;
import model.*;
import service.EligibilityService;
import java.sql.Date;
import java.util.*;
public class BloodBankController {
    private final DonorDAO donorDAO = new DonorDAO();
    private final BloodUnitDAO unitDAO = new BloodUnitDAO();
    private final BloodRequestDAO requestDAO = new BloodRequestDAO();
    private final UserDAO userDAO = new UserDAO();
    private final AuditDAO auditDAO = new AuditDAO();
    private final User currentUser;

    public BloodBankController(User currentUser) {
        this.currentUser = currentUser;
    }

    public User getCurrentUser() { return currentUser; }

    public void addDonor(String name, String group, String phone, String location, String notes) throws Exception {
        Donor d = new Donor();
        d.setFullName(name);
        d.setBloodGroup(group);
        d.setPhone(phone);
        d.setLocation(location);
        d.setMedicalNotes(notes);
        donorDAO.insertDonor(d);
        auditDAO.log(currentUser.getUsername(), "ADD_DONOR", name + " (" + group + ")");
    }
    public List<Donor> searchDonors(String group, String location, boolean activeOnly) throws Exception {
        return donorDAO.searchDonors(group, location, activeOnly);
    }

    public void toggleDonorActive(int donorId, boolean active) throws Exception {
        donorDAO.setActive(donorId, active);
        auditDAO.log(currentUser.getUsername(), "DONOR_STATUS", "ID " + donorId + " active=" + active);
    }

    public String screenAndDonate(int donorId, double weight, double hb, int sys, int dia,
                                  boolean qPassed, String unitCode, String component) throws Exception {
        Donor d = donorDAO.findById(donorId);
        if (d == null) throw new IllegalArgumentException("Donor not found");
        if (!d.isActive()) throw new IllegalStateException("Donor is inactive");

        int minDays = userDAO.getIntSetting("min_donation_interval_days", 56);
        Date last = d.getLastDonationDate();
        if (last != null && !EligibilityService.isEligible(last.toLocalDate(), minDays)) {
            return "INELIGIBLE: Next eligible date is " + EligibilityService.nextEligibleDate(last.toLocalDate(), minDays);
        }

        String eval = EligibilityService.evaluateScreening(weight, hb, sys, dia, qPassed);
        String[] parts = eval.split(":", 2);
        String status = parts[0];
        String reason = parts.length > 1 ? parts[1] : "";

        donorDAO.recordScreening(donorId, weight, hb, sys, dia, qPassed, status, reason);
        if (!"ACCEPTED".equals(status)) {
            auditDAO.log(currentUser.getUsername(), "SCREEN_DEFERRED", "Donor " + donorId + ": " + reason);
            return "DEFERRED: " + reason;
        }

        unitDAO.recordDonation(donorId, unitCode, component);
        auditDAO.log(currentUser.getUsername(), "RECORD_DONATION", "Unit " + unitCode + " (QUARANTINE)");
        return "ACCEPTED: Donation recorded in QUARANTINE as " + unitCode;
    }

    public void releaseUnit(int unitId, boolean passed) throws Exception {
        unitDAO.updateTestAndRelease(unitId, passed);
        auditDAO.log(currentUser.getUsername(), "TEST_RELEASE", "Unit " + unitId + " passed=" + passed);
    }

    public List<BloodUnit> getAllUnits() throws Exception {
        unitDAO.markExpiredUnits();
        return unitDAO.findAll();
    }

    public void submitRequest(String hospital, String patientRef, String group, String component, int units, String urgency) throws Exception {
        BloodRequest r = new BloodRequest();
        r.setHospitalName(hospital);
        r.setPatientRef(patientRef);
        r.setBloodGroup(group);
        r.setComponent(component);
        r.setUnitsRequested(units);
        r.setUrgency(urgency);
        requestDAO.createRequest(r);
        auditDAO.log(currentUser.getUsername(), "CREATE_REQUEST", hospital + " needs " + units + "x " + group);
    }

    public void setRequestStatus(int requestId, String status) throws Exception {
        requestDAO.updateStatus(requestId, status);
        auditDAO.log(currentUser.getUsername(), "REQUEST_STATUS", "ID " + requestId + " -> " + status);
    }

    public List<String> issueRequest(int requestId) throws Exception {
        List<String> codes = requestDAO.issueUnitsForRequest(requestId);
        auditDAO.log(currentUser.getUsername(), "ISSUE_BLOOD", "Request " + requestId + " units=" + codes);
        return codes;
    }

    public List<BloodRequest> getAllRequests() throws Exception {
        return requestDAO.findAll();
    }

    public String buildAlertsSummary(String component) throws Exception {
        int threshold = userDAO.getIntSetting("low_stock_threshold", 3);
        int expiryDays = userDAO.getIntSetting("expiry_alert_days", 7);
        Map<String, Integer> counts = unitDAO.availableCountsByGroup(component);

        List<String> lowGroups = new ArrayList<>();
        for (String g : List.of("O-","O+","A-","A+","B-","B+","AB-","AB+")) {
            if (counts.getOrDefault(g, 0) < threshold) {
                lowGroups.add(g + "=" + counts.getOrDefault(g, 0));
            }
        }
        int expiring = unitDAO.countExpiringWithin(expiryDays);
        return "Low stock (<" + threshold + " " + component + "): " +
               (lowGroups.isEmpty() ? "None" : String.join(", ", lowGroups)) +
               " | Expiring in " + expiryDays + "d: " + expiring;
    }

    public List<User> getUsers() throws Exception { return userDAO.findAll(); }
    public List<String[]> getAuditLogs() throws Exception { return auditDAO.recentLogs(50); }
}
