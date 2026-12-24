package com.mycompany.tailoringmanagement;
import java.math.BigDecimal;
import java.time.LocalDate;
public record OrderModel(int id,int customerId,String customerName,String garment,String fabric,int quantity,BigDecimal total,LocalDate orderDate,LocalDate delivery,String status,String notes,Integer measurementId) {}
