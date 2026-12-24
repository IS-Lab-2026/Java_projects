package com.clinic.controller;

import com.clinic.dao.AuditDAO;
import com.clinic.dao.PatientDAO;
import com.clinic.dao.TreatmentDAO;
import com.clinic.dao.VisitDAO;
import com.clinic.model.Patient;
import com.clinic.model.Treatment;
import com.clinic.model.User;
import com.clinic.model.Visit;
import com.clinic.view.HistoryPanel;
import java.awt.print.PrinterException;
import java.util.List;
import javax.swing.Timer;

public class HistoryController {

    private final HistoryPanel view;
    private final User currentUser;
    private final PatientDAO patientDAO = new PatientDAO();
    private final VisitDAO visitDAO = new VisitDAO();
    private final TreatmentDAO treatmentDAO = new TreatmentDAO();

    public HistoryController(HistoryPanel view, User currentUser) {
        this.view = view;
        this.currentUser = currentUser;
        initController();
    }

    private void initController() {
        boolean canUpdate = "DOCTOR".equalsIgnoreCase(currentUser.getRole())
                || "ADMIN".equalsIgnoreCase(currentUser.getRole());
        view.setStatusUpdateEnabled(canUpdate);

        refreshPatients();

        view.addPatientSelectListener(e -> {
            if (!view.isRefreshing()) {
                loadSelectedPatientHistory();
            }
        });
        view.addRefreshListener(e -> refreshPatients());
        view.addPrintListener(e -> printPatientReport());
        view.addFollowUpsListener(e -> showUpcomingFollowUps());
        view.addUpdateStatusListener(e -> updateTreatmentStatus());

        // Auto-sync every 5 seconds when visible
        new Timer(5000, e -> {
            if (view.isShowing() && !view.isDropdownOpen()) {
                refreshPatients();
            }
        }).start();
    }

    public void refreshPatients() {
        List<Patient> patients = patientDAO.getAllPatients();
        view.populatePatients(patients);
        loadSelectedPatientHistory();
    }

    private void loadSelectedPatientHistory() {
        Patient p = view.getSelectedPatient();
        if (p == null) {
            view.clearHistory("No patients registered yet.");
            return;
        }

        String allergies = (p.getAllergies() == null || p.getAllergies().trim().isEmpty())
                ? "None" : p.getAllergies();
        String summary = p.getPatientCode() + " | " + p.getFullName()
                + " | DOB: " + p.getDateOfBirth()
                + " | Blood: " + p.getBloodGroup()
                + " | Allergies: " + allergies;

        List<Visit> visits = visitDAO.getVisitsByPatient(p.getPatientId());
        List<Treatment> treatments = treatmentDAO.getTreatmentsByPatient(p.getPatientId());
        view.displayHistory(summary, visits, treatments);
    }

    private void updateTreatmentStatus() {
        int treatmentId = view.getSelectedTreatmentId();
        if (treatmentId == -1) {
            view.showInfo("Please select a treatment row from the bottom table first.");
            return;
        }
        String newStatus = view.getSelectedNewStatus();

        if (treatmentDAO.updateTreatmentStatus(treatmentId, newStatus)) {
            AuditDAO.log(currentUser.getUserId(), "UPDATED_TREATMENT_STATUS",
                    "Treatment #" + treatmentId + " -> " + newStatus);
            view.showInfo("Treatment status updated to: " + newStatus);
            loadSelectedPatientHistory();
        } else {
            view.showError("Failed to update status.");
        }
    }

    private void showUpcomingFollowUps() {
        List<Treatment> list = treatmentDAO.getUpcomingFollowUps();
        if (list.isEmpty()) {
            view.showInfo("No pending follow-up appointments scheduled.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Treatment t : list) {
            Patient p = patientDAO.getPatientById(t.getPatientId());
            String pName = (p != null) ? p.getPatientCode() + " - " + p.getFullName() : "Patient #" + t.getPatientId();
            sb.append("• Follow-Up Date: ").append(t.getFollowUpDate())
              .append(" | ").append(pName)
              .append(" | Treatment: ").append(t.getMedicationOrProcedure())
              .append(" (").append(t.getStatus()).append(")\n");
        }
        view.showFollowUpsDialog(sb.toString());
    }

    private void printPatientReport() {
        Patient p = view.getSelectedPatient();
        if (p == null) {
            view.showInfo("Please select a patient first.");
            return;
        }

        StringBuilder report = new StringBuilder();
        report.append("============================================================\n");
        report.append("       MEDICAL TRACKING & TREATMENT HISTORY REPORT\n");
        report.append("============================================================\n");
        report.append("Patient Code : ").append(p.getPatientCode()).append("\n");
        report.append("Full Name    : ").append(p.getFullName()).append("\n");
        report.append("DOB / Gender : ").append(p.getDateOfBirth()).append(" / ").append(p.getGender()).append("\n");
        report.append("Phone        : ").append(p.getPhone()).append("\n");
        report.append("Blood Group  : ").append(p.getBloodGroup()).append("\n");
        report.append("Allergies    : ").append(p.getAllergies()).append("\n\n");

        report.append("--- CONSULTATION & DIAGNOSIS HISTORY ---\n");
        List<Visit> visits = visitDAO.getVisitsByPatient(p.getPatientId());
        if (visits.isEmpty()) {
            report.append("No visits recorded.\n");
        } else {
            for (Visit v : visits) {
                report.append("• [").append(v.getVisitDate()).append("] Dr. ").append(v.getDoctorName())
                      .append("\n  Vitals: BP=").append(v.getBloodPressure())
                      .append(", Temp=").append(v.getTemperature())
                      .append(", Weight=").append(v.getWeightKg()).append(" kg\n")
                      .append("  Symptoms : ").append(v.getSymptoms()).append("\n")
                      .append("  Diagnosis: ").append(v.getDiagnosis()).append("\n\n");
            }
        }

        report.append("--- TREATMENT & PRESCRIPTION HISTORY ---\n");
        List<Treatment> treatments = treatmentDAO.getTreatmentsByPatient(p.getPatientId());
        if (treatments.isEmpty()) {
            report.append("No treatments recorded.\n");
        } else {
            for (Treatment t : treatments) {
                report.append("• ").append(t.getMedicationOrProcedure())
                      .append(" (").append(t.getDosage()).append(", ")
                      .append(t.getFrequency()).append(", ").append(t.getDuration()).append(")\n")
                      .append("  Status: ").append(t.getStatus())
                      .append(" | Follow-Up: ").append(t.getFollowUpDate() == null ? "N/A" : t.getFollowUpDate())
                      .append(" | By: ").append(t.getRecordedByName()).append("\n\n");
            }
        }

        try {
            if (view.printTextReport(report.toString())) {
                AuditDAO.log(currentUser.getUserId(), "PRINTED_REPORT", p.getPatientCode());
            }
        } catch (PrinterException ex) {
            view.showError("Print error: " + ex.getMessage());
        }
    }
}