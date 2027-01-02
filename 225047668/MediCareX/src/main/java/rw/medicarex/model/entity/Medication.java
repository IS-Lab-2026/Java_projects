package rw.medicarex.model.entity;

public class Medication {
    private int id;
    private final int patientId;
    private final String name;
    private final String instructions;
    private final int quantityPerDose;
    private final int compartmentNumber;
    private final int stockQuantity;
    private final int refillThreshold;

    public Medication(int patientId, String name, String instructions,
                      int quantityPerDose, int compartmentNumber,
                      int stockQuantity, int refillThreshold) {
        this.patientId = patientId;
        this.name = name;
        this.instructions = instructions;
        this.quantityPerDose = quantityPerDose;
        this.compartmentNumber = compartmentNumber;
        this.stockQuantity = stockQuantity;
        this.refillThreshold = refillThreshold;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPatientId() { return patientId; }
    public String getName() { return name; }
    public String getInstructions() { return instructions; }
    public int getQuantityPerDose() { return quantityPerDose; }
    public int getCompartmentNumber() { return compartmentNumber; }
    public int getStockQuantity() { return stockQuantity; }
    public int getRefillThreshold() { return refillThreshold; }
}