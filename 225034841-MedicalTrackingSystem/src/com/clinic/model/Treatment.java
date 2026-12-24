package com.clinic.model;

import java.sql.Date;
import java.sql.Timestamp;

public class Treatment {
    private int treatmentId;
    private int visitId;
    private int patientId;
    private String medicationOrProcedure;
    private String dosage;
    private String frequency;
    private String duration;
    private String instructions;
    private double cost;
    private String status; // Ongoing, Completed, Follow-Up Required
    private Date followUpDate;
    private int recordedBy;
    private String recordedByName; // For display in history tables
    private Timestamp createdAt;

    public Treatment() {}

    public int getTreatmentId() { return treatmentId; }
    public void setTreatmentId(int treatmentId) { this.treatmentId = treatmentId; }

    public int getVisitId() { return visitId; }
    public void setVisitId(int visitId) { this.visitId = visitId; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public String getMedicationOrProcedure() { return medicationOrProcedure; }
    public void setMedicationOrProcedure(String medicationOrProcedure) { this.medicationOrProcedure = medicationOrProcedure; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getFollowUpDate() { return followUpDate; }
    public void setFollowUpDate(Date followUpDate) { this.followUpDate = followUpDate; }

    public int getRecordedBy() { return recordedBy; }
    public void setRecordedBy(int recordedBy) { this.recordedBy = recordedBy; }

    public String getRecordedByName() { return recordedByName; }
    public void setRecordedByName(String recordedByName) { this.recordedByName = recordedByName; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}