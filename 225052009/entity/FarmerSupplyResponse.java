
package sarurasoko.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "farmer_supply_responses")
public class FarmerSupplyResponse {

    public enum ResponseStatus {
        PENDING,
        ACCEPTED,
        REJECTED,
        WITHDRAWN
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demand_id", nullable = false)
    private BuyerDemand demand;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id", nullable = false)
    private User farmer;

@ManyToOne(fetch = FetchType.LAZY, optional = true)
@JoinColumn(name = "produce_id", nullable = true)
private Produce produce;

    // Quantity offered in the farmer's produce listing unit.
    @Column(nullable = false, precision = 18, scale = 8)
    private BigDecimal offeredQuantity;

    // Offered quantity converted into the common base unit.
    @Column(nullable = false, precision = 18, scale = 8)
    private BigDecimal normalizedQuantity;

    // Farmer's produce unit recorded when responding.
    @Column(nullable = false, length = 30)
    private String unit;

    // Farmer's fixed price recorded when responding.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    // Unit used for the farmer's listed price.
    @Column(nullable = false, length = 30)
    private String priceUnit;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal totalPrice;

    @Column(nullable = false, length = 10)
    private String currency;

    // Product name recorded when the response is submitted.
    @Column(nullable = false, length = 100)
    private String productName;

    // Expected harvest date recorded for future supply.
    private LocalDate expectedHarvestDate;

    @Column(length = 500)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ResponseStatus status = ResponseStatus.PENDING;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public FarmerSupplyResponse() {
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public BuyerDemand getDemand() {
        return demand;
    }

    public void setDemand(BuyerDemand demand) {
        this.demand = demand;
    }

    public User getFarmer() {
        return farmer;
    }

    public void setFarmer(User farmer) {
        this.farmer = farmer;
    }

    public Produce getProduce() {
        return produce;
    }

    public void setProduce(Produce produce) {
        this.produce = produce;
    }

    public BigDecimal getOfferedQuantity() {
        return offeredQuantity;
    }

    public void setOfferedQuantity(BigDecimal offeredQuantity) {
        this.offeredQuantity = offeredQuantity;
    }

    public BigDecimal getNormalizedQuantity() {
        return normalizedQuantity;
    }

    public void setNormalizedQuantity(BigDecimal normalizedQuantity) {
        this.normalizedQuantity = normalizedQuantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public String getPriceUnit() {
        return priceUnit;
    }

    public void setPriceUnit(String priceUnit) {
        this.priceUnit = priceUnit;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public LocalDate getExpectedHarvestDate() {
        return expectedHarvestDate;
    }

    public void setExpectedHarvestDate(LocalDate expectedHarvestDate) {
        this.expectedHarvestDate = expectedHarvestDate;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ResponseStatus getStatus() {
        return status;
    }

    public void setStatus(ResponseStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

