
package rw.medicarex.model.service;

import rw.medicarex.model.dao.MedicationDAO;
import rw.medicarex.model.entity.Medication;

import java.sql.SQLException;
import java.util.List;

public class MedicationService {

    private final MedicationDAO medicationDAO;

    // Connect the service to the DAO
    public MedicationService() {
        this.medicationDAO = new MedicationDAO();
    }

    // Validate and save a medication
    public void registerMedication(Medication medication)
            throws SQLException {

        if (medication == null) {
            throw new IllegalArgumentException(
                "Medication information cannot be empty."
            );
        }

        if (medication.getPatientId() <= 0) {
            throw new IllegalArgumentException(
                "Invalid patient ID."
            );
        }

        if (medication.getName() == null ||
            medication.getName().trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Medication name is required."
            );
        }

        if (medication.getQuantityPerDose() <= 0) {
            throw new IllegalArgumentException(
                "Quantity per dose must be greater than zero."
            );
        }

        if (medication.getCompartmentNumber() <= 0) {
            throw new IllegalArgumentException(
                "Compartment number must be greater than zero."
            );
        }

        if (medication.getStockQuantity() < 0) {
            throw new IllegalArgumentException(
                "Stock quantity cannot be negative."
            );
        }

        if (medication.getRefillThreshold() < 0) {
            throw new IllegalArgumentException(
                "Refill threshold cannot be negative."
            );
        }

        // Save only after validation succeeds
        medicationDAO.add(medication);
    }

    // Retrieve all registered medications
    public List<Medication> getAllMedications()
            throws SQLException {

        return medicationDAO.findAll();
    }

    public void updateStock(int medicationId, int quantity)
            throws SQLException {
        if (medicationId <= 0) throw new IllegalArgumentException("Invalid medication.");
        if (quantity < 0) throw new IllegalArgumentException("Stock cannot be negative.");
        medicationDAO.updateStock(medicationId, quantity);
    }
}
