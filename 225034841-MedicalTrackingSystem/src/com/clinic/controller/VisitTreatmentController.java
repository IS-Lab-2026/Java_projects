package com.clinic.controller;

import com.clinic.dao.AuditDAO;
import com.clinic.dao.BillDAO;
import com.clinic.dao.PatientDAO;
import com.clinic.dao.ServiceCatalogDAO;
import com.clinic.dao.TreatmentDAO;
import com.clinic.dao.UserDAO;
import com.clinic.dao.VisitDAO;
import com.clinic.model.Bill;
import com.clinic.model.Patient;
import com.clinic.model.ServiceItem;
import com.clinic.model.Treatment;
import com.clinic.model.User;
import com.clinic.model.Visit;
import com.clinic.view.VisitTreatmentPanel;
import java.awt.Color;
import java.sql.Date;
import java.util.List;
import javax.swing.Timer;

public class VisitTreatmentController {

    private final VisitTreatmentPanel view;
    private final User currentUser;
    private final PatientDAO patientDAO = new PatientDAO();
    private final UserDAO userDAO = new UserDAO();
    private final VisitDAO visitDAO = new VisitDAO();
    private final TreatmentDAO treatmentDAO = new TreatmentDAO();
    private final BillDAO billDAO = new BillDAO();
    private final ServiceCatalogDAO catalogDAO = new ServiceCatalogDAO();

    public VisitTreatmentController(VisitTreatmentPanel view, User currentUser) {
        this.view = view;
        this.currentUser = currentUser;
        initController();
    }

    private void initController() {
        boolean canPrescribe = "DOCTOR".equalsIgnoreCase(currentUser.getRole())
                || "ADMIN".equalsIgnoreCase(currentUser.getRole());
        view.setPrescribeAllowed(canPrescribe);

        refreshData();

        view.addRefreshListener(e -> refreshData());
        view.addPatientSelectListener(e -> {
            if (!view.isRefreshingLists()) {
                updateAllergyBanner();
            }
        });
        view.addConsultCatalogListener(e -> {
            if (!view.isRefreshingLists()) {
                onConsultCatalogSelected();
            }
        });
        view.addTreatmentCatalogListener(e -> {
            if (!view.isRefreshingLists()) {
                onTreatmentCatalogSelected();
            }
        });
        view.addSaveListener(e -> saveVisitAndTreatment());
        view.addClearListener(e -> view.clearForm());

        // Auto-sync dropdowns, catalog & billing status every 5 seconds
        new Timer(5000, e -> {
            if (view.isShowing() && !view.isDropdownOpen()) {
                refreshData();
            }
        }).start();
    }

    public void refreshData() {
        List<Patient> patients = patientDAO.getAllPatients();
        List<User> doctors = userDAO.getDoctors();
        view.populateDropdowns(patients, doctors, currentUser.getUserId());
        view.populateServiceCatalogs(catalogDAO.getAllServices());
        updateAllergyBanner();
    }

    private void onConsultCatalogSelected() {
        ServiceItem item = view.getSelectedConsultCatalog();
        if (item != null && item.getServiceId() > 0) {
            view.setConsultationFeeText(String.format("%.2f", item.getUnitPrice()));
        }
    }

    private void onTreatmentCatalogSelected() {
        ServiceItem item = view.getSelectedTreatmentCatalog();
        if (item != null && item.getServiceId() > 0) {
            view.setMedicationText(item.getServiceName());
            view.setTreatmentCostText(String.format("%.2f", item.getUnitPrice()));
        }
    }

    private void updateAllergyBanner() {
        Patient p = view.getSelectedPatient();
        if (p == null) {
            view.setAlertText("No registered patients found. Register a patient first.");
            view.setBillingStatus("Billing: --", new Color(90, 90, 90));
            return;
        }
        String allergies = (p.getAllergies() == null || p.getAllergies().trim().isEmpty())
                ? "None recorded"
                : p.getAllergies().trim();
        String blood = (p.getBloodGroup() == null || p.getBloodGroup().trim().isEmpty())
                ? "Unknown"
                : p.getBloodGroup();
        view.setAlertText("ALERT for " + p.getFullName() + " | Blood Group: " + blood + " | Known Allergies: " + allergies);

        Bill latestBill = billDAO.getLatestBillByPatient(p.getPatientId());
        if (latestBill == null) {
            view.setBillingStatus("Latest Bill: None yet", new Color(90, 90, 90));
        } else if ("PAID".equalsIgnoreCase(latestBill.getPaymentStatus())) {
            view.setBillingStatus("Latest Bill (" + latestBill.getBillCode() + "): PAID", new Color(22, 128, 72));
        } else if ("PARTIAL".equalsIgnoreCase(latestBill.getPaymentStatus())) {
            view.setBillingStatus(
                String.format("Latest Bill (%s): PARTIAL (Due: %,.2f)", latestBill.getBillCode(), latestBill.getBalanceDue()),
                new Color(180, 95, 0)
            );
        } else {
            view.setBillingStatus(
                String.format("Latest Bill (%s): PENDING (Due: %,.2f)", latestBill.getBillCode(), latestBill.getBalanceDue()),
                new Color(180, 45, 45)
            );
        }
    }

    private void saveVisitAndTreatment() {
        Patient patient = view.getSelectedPatient();
        User doctor = view.getSelectedDoctor();

        if (patient == null || doctor == null) {
            view.showInfo("Please select both a Patient and a Doctor.");
            return;
        }

        String symptoms = view.getSymptoms();
        String diagnosis = view.getDiagnosis();
        String medication = view.getMedication();

        if (symptoms.isEmpty() || diagnosis.isEmpty() || medication.isEmpty()) {
            view.showWarning("Symptoms, Diagnosis, and Medication/Procedure are required.");
            return;
        }

        double weight = 0.0;
        String weightStr = view.getWeightText();
        if (!weightStr.isEmpty()) {
            try {
                weight = Double.parseDouble(weightStr);
            } catch (NumberFormatException ex) {
                view.showWarning("Weight must be a valid number (e.g., 68.5).");
                return;
            }
        }

        double consultationFee = 0.0;
        String consultStr = view.getConsultationFeeText();
        if (!consultStr.isEmpty()) {
            try {
                consultationFee = Double.parseDouble(consultStr);
                if (consultationFee < 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                view.showWarning("Consultation Fee must be a valid non-negative number.");
                return;
            }
        }

        double treatmentCost = 0.0;
        String treatCostStr = view.getTreatmentCostText();
        if (!treatCostStr.isEmpty()) {
            try {
                treatmentCost = Double.parseDouble(treatCostStr);
                if (treatmentCost < 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                view.showWarning("Treatment Price must be a valid non-negative number.");
                return;
            }
        }

        Date followUpDate = null;
        String followUpStr = view.getFollowUpDateText();
        if (!followUpStr.isEmpty()) {
            try {
                followUpDate = Date.valueOf(followUpStr);
            } catch (IllegalArgumentException ex) {
                view.showWarning("Invalid Follow-Up Date. Use YYYY-MM-DD (e.g., 2026-12-15).");
                return;
            }
        }

        Visit visit = new Visit();
        visit.setPatientId(patient.getPatientId());
        visit.setDoctorId(doctor.getUserId());
        visit.setBloodPressure(view.getBloodPressure());
        visit.setTemperature(view.getTemperature());
        visit.setWeightKg(weight);
        visit.setSymptoms(symptoms);
        visit.setDiagnosis(diagnosis);

        int visitId = visitDAO.addVisit(visit);
        if (visitId <= 0) {
            view.showError("Failed to save visit record.");
            return;
        }

        Treatment treatment = new Treatment();
        treatment.setVisitId(visitId);
        treatment.setPatientId(patient.getPatientId());
        treatment.setMedicationOrProcedure(medication);
        treatment.setDosage(view.getDosage());
        treatment.setFrequency(view.getFrequency());
        treatment.setDuration(view.getDuration());
        treatment.setCost(treatmentCost);
        treatment.setStatus(view.getStatus());
        treatment.setFollowUpDate(followUpDate);
        treatment.setInstructions(view.getInstructions());
        treatment.setRecordedBy(currentUser.getUserId());

        if (treatmentDAO.addTreatment(treatment)) {
            billDAO.createBillForVisit(patient.getPatientId(), visitId, consultationFee);
            AuditDAO.log(currentUser.getUserId(), "RECORDED_VISIT_TREATMENT",
                    patient.getPatientCode() + " (Visit #" + visitId + ")");

            double totalCharge = consultationFee + treatmentCost;
            view.showInfo(String.format(
                "Visit, treatment, and bill recorded successfully!\nTotal Charge: %,.2f\n(Patient can now pay at Billing & Accounting.)",
                totalCharge
            ));
            view.clearForm();
            updateAllergyBanner();
        } else {
            view.showError("Visit saved, but failed to save treatment.");
        }
    }
}