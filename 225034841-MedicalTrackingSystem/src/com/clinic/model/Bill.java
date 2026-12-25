package com.clinic.model;

import java.sql.Timestamp;

public class Bill {
    private int billId;
    private String billCode;
    private int patientId;
    private int visitId;
    private double consultationFee;
    private double treatmentTotal;
    private double discount;
    private double totalAmount;
    private double amountPaid;
    private String paymentMethod; // Cash, Mobile Money, Card, Insurance, Unpaid
    private String paymentStatus; // PENDING, PARTIAL, PAID
    private String notes;
    private int billedBy;
    private Timestamp createdAt;
    private Timestamp paidAt;

    // Display fields for tables & receipts (not stored directly in bills table)
    private String patientCode;
    private String patientName;
    private String visitDate;
    private String billedByName;

    public Bill() {
        this.paymentMethod = "Unpaid";
        this.paymentStatus = "PENDING";
    }

    public void recalculateTotal() {
        this.totalAmount = Math.max(0.0, (this.consultationFee + this.treatmentTotal) - this.discount);
    }

    public double getBalanceDue() {
        return Math.max(0.0, this.totalAmount - this.amountPaid);
    }

    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }

    public String getBillCode() { return billCode; }
    public void setBillCode(String billCode) { this.billCode = billCode; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public int getVisitId() { return visitId; }
    public void setVisitId(int visitId) { this.visitId = visitId; }

    public double getConsultationFee() { return consultationFee; }
    public void setConsultationFee(double consultationFee) { this.consultationFee = consultationFee; }

    public double getTreatmentTotal() { return treatmentTotal; }
    public void setTreatmentTotal(double treatmentTotal) { this.treatmentTotal = treatmentTotal; }

    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public double getAmountPaid() { return amountPaid; }
    public void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public int getBilledBy() { return billedBy; }
    public void setBilledBy(int billedBy) { this.billedBy = billedBy; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getPaidAt() { return paidAt; }
    public void setPaidAt(Timestamp paidAt) { this.paidAt = paidAt; }

    public String getPatientCode() { return patientCode; }
    public void setPatientCode(String patientCode) { this.patientCode = patientCode; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getVisitDate() { return visitDate; }
    public void setVisitDate(String visitDate) { this.visitDate = visitDate; }

    public String getBilledByName() { return billedByName; }
    public void setBilledByName(String billedByName) { this.billedByName = billedByName; }
}