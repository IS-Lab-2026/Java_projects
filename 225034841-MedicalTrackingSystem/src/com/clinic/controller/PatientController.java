package com.clinic.controller;

import com.clinic.dao.AuditDAO;
import com.clinic.dao.PatientDAO;
import com.clinic.model.Patient;
import com.clinic.model.User;
import com.clinic.view.PatientPanel;
import java.sql.Date;
import java.util.List;
import javax.swing.Timer;

public class PatientController {

    private final PatientPanel view;
    private final User currentUser;
    private final PatientDAO patientDAO;

    public PatientController(PatientPanel view, User currentUser) {
        this.view = view;
        this.currentUser = currentUser;
        this.patientDAO = new PatientDAO();
        initController();
    }

    private void initController() {
        view.setDeleteEnabled("ADMIN".equalsIgnoreCase(currentUser.getRole()));
        resetForm();
        loadPatients();

        view.addSaveListener(e -> savePatient());
        view.addUpdateListener(e -> updatePatient());
        view.addDeleteListener(e -> deletePatient());
        view.addClearListener(e -> resetForm());
        view.addSearchListener(e -> searchPatients());
        view.addShowAllListener(e -> {
            view.clearSearch();
            loadPatients();
        });
        view.addRowSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !view.isAutoRefreshing() && view.getSelectedTableRow() != -1) {
                view.populateFormFromSelectedRow();
            }
        });

        // Auto-sync every 5 seconds when visible
        new Timer(5000, e -> {
            if (view.isShowing()) {
                autoRefresh();
            }
        }).start();
    }

    private void loadPatients() {
        List<Patient> list = patientDAO.getAllPatients();
        view.displayPatients(list, -1);
    }

    private void searchPatients() {
        String keyword = view.getSearchKeyword();
        List<Patient> list = keyword.isEmpty()
                ? patientDAO.getAllPatients()
                : patientDAO.searchPatients(keyword);
        view.displayPatients(list, -1);
    }

    private void autoRefresh() {
        String keyword = view.getSearchKeyword();
        List<Patient> list = keyword.isEmpty()
                ? patientDAO.getAllPatients()
                : patientDAO.searchPatients(keyword);
        view.displayPatients(list, view.getSelectedPatientId());
    }

    private Patient buildValidatedPatient() {
        String name = view.getFullName();
        String dobStr = view.getDobText();
        String phone = view.getPhone();

        if (name.isEmpty() || dobStr.isEmpty() || phone.isEmpty()) {
            view.showWarning("Full Name, Date of Birth, and Phone are required.");
            return null;
        }

        Date dob;
        try {
            dob = Date.valueOf(dobStr);
        } catch (IllegalArgumentException ex) {
            view.showWarning("Invalid Date of Birth. Use format YYYY-MM-DD (e.g., 1995-04-20).");
            return null;
        }

        Patient p = new Patient();
        p.setPatientId(view.getSelectedPatientId());
        p.setPatientCode(view.getPatientCode());
        p.setFullName(name);
        p.setDateOfBirth(dob);
        p.setGender(view.getGender());
        p.setPhone(phone);
        p.setBloodGroup(view.getBloodGroup());
        p.setAllergies(view.getAllergies());
        p.setEmergencyContact(view.getEmergencyContact());
        return p;
    }

    private void savePatient() {
        Patient p = buildValidatedPatient();
        if (p == null) return;

        if (patientDAO.addPatient(p)) {
            AuditDAO.log(currentUser.getUserId(), "CREATED_PATIENT", p.getPatientCode());
            view.showInfo("Patient registered successfully!");
            resetForm();
            loadPatients();
        } else {
            view.showError("Failed to register patient.");
        }
    }

    private void updatePatient() {
        if (view.getSelectedPatientId() == -1) return;
        Patient p = buildValidatedPatient();
        if (p == null) return;

        if (patientDAO.updatePatient(p)) {
            AuditDAO.log(currentUser.getUserId(), "UPDATED_PATIENT", p.getPatientCode());
            view.showInfo("Patient updated successfully!");
            resetForm();
            loadPatients();
        } else {
            view.showError("Failed to update patient.");
        }
    }

    private void deletePatient() {
        if (view.getSelectedPatientId() == -1) {
            view.showInfo("Please select a patient from the table first.");
            return;
        }
        if (view.confirmDelete("Delete patient " + view.getPatientCode() + " and all their medical history?")) {
            String code = view.getPatientCode();
            if (patientDAO.deletePatient(view.getSelectedPatientId())) {
                AuditDAO.log(currentUser.getUserId(), "DELETED_PATIENT", code);
                view.showInfo("Patient deleted.");
                resetForm();
                loadPatients();
            }
        }
    }

    private void resetForm() {
        view.resetFormFields(patientDAO.generateNextPatientCode());
    }
}