
package rw.medicarex.controller;

import rw.medicarex.model.entity.Medication;
import rw.medicarex.model.service.MedicationService;

import java.sql.SQLException;
import java.util.List;

public class MedicationController {

    private final MedicationService medicationService;

    public MedicationController() {
        this.medicationService = new MedicationService();
    }

    // Register a new medication
    public String registerMedication(Medication medication) {

        try {
            medicationService.registerMedication(medication);

            return "Medication registered successfully.";

        } catch (IllegalArgumentException e) {
            return "Validation error: " + e.getMessage();

        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    // Retrieve all medications
    public List<Medication> getAllMedications()
            throws SQLException {

        return medicationService.getAllMedications();
    }

    public String updateStock(int medicationId, int quantity) {
        try {
            medicationService.updateStock(medicationId, quantity);
            return "Stock quantity updated successfully.";
        } catch (IllegalArgumentException e) {
            return "Validation error: " + e.getMessage();
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }
}
