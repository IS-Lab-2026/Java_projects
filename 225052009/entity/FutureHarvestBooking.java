
package sarurasoko.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "future_harvest_bookings")
public class FutureHarvestBooking {

    public enum BookingStatus {
        REQUESTED,
ACCEPTED,
REJECTED,
FULFILLED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produce_id", nullable = false)
    private Produce produce;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    // Quantity converted into the farmer's listing unit.
    @Column(nullable = false, precision = 18, scale = 8)
    private BigDecimal requestedQuantity;

    // Original quantity entered by the buyer.
    @Column(nullable = false, precision = 18, scale = 8)
    private BigDecimal buyerRequestedQuantity;

    // Original measurement unit selected by the buyer.
    @Column(nullable = false, length = 30)
    private String buyerRequestedUnit;

    // Farmer's listed price at the time of booking.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    // Measurement unit used for the listed price.
    @Column(nullable = false, length = 30)
    private String priceUnit;

    // Total booking value.
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal totalPrice;
    // Currency used when the booking was submitted.
@Column(nullable = false, length = 10)
private String currency;

    // Expected harvest date recorded when the booking is submitted.
    @Column(nullable = false)
    private LocalDate expectedHarvestDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.REQUESTED;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public FutureHarvestBooking() {
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Produce getProduce() {
        return produce;
    }

    public void setProduce(Produce produce) {
        this.produce = produce;
    }

    public User getBuyer() {
        return buyer;
    }

    public void setBuyer(User buyer) {
        this.buyer = buyer;
    }

    public BigDecimal getRequestedQuantity() {
        return requestedQuantity;
    }

    public void setRequestedQuantity(BigDecimal requestedQuantity) {
        this.requestedQuantity = requestedQuantity;
    }

    public BigDecimal getBuyerRequestedQuantity() {
        return buyerRequestedQuantity;
    }

    public void setBuyerRequestedQuantity(
            BigDecimal buyerRequestedQuantity) {
        this.buyerRequestedQuantity = buyerRequestedQuantity;
    }

    public String getBuyerRequestedUnit() {
        return buyerRequestedUnit;
    }

    public void setBuyerRequestedUnit(String buyerRequestedUnit) {
        this.buyerRequestedUnit = buyerRequestedUnit;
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
    public LocalDate getExpectedHarvestDate() {
        return expectedHarvestDate;
    }

    public void setExpectedHarvestDate(LocalDate expectedHarvestDate) {
        this.expectedHarvestDate = expectedHarvestDate;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
