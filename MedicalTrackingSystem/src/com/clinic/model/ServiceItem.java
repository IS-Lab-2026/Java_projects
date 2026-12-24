package com.clinic.model;

public class ServiceItem {
    private int serviceId;
    private String serviceName;
    private String category;
    private double unitPrice;

    public ServiceItem() {}

    public ServiceItem(int serviceId, String serviceName, String category, double unitPrice) {
        this.serviceId = serviceId;
        this.serviceName = serviceName;
        this.category = category;
        this.unitPrice = unitPrice;
    }

    public int getServiceId() { return serviceId; }
    public void setServiceId(int serviceId) { this.serviceId = serviceId; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    @Override
    public String toString() {
        if (serviceId <= 0) {
            return serviceName;
        }
        return String.format("%s [%s] - %,.2f", serviceName, category, unitPrice);
    }
}