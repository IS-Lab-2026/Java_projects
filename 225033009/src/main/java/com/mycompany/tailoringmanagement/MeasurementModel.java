package com.mycompany.tailoringmanagement;
import java.math.BigDecimal;
public record MeasurementModel(int id, int customerId, String customerName, String phone, BigDecimal chest, BigDecimal waist, BigDecimal hips, BigDecimal shoulder, BigDecimal sleeveLength, BigDecimal garmentLength, BigDecimal inseam, BigDecimal neck, String notes, java.sql.Timestamp measuredAt) {
 public BigDecimal[] values(){return new BigDecimal[]{chest,waist,hips,shoulder,sleeveLength,garmentLength,inseam,neck};}
}
