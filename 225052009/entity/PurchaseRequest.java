
package sarurasoko.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "purchase_requests")
public class PurchaseRequest {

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
    @Column(precision = 18, scale = 8)
    private BigDecimal buyerRequestedQuantity;

    // Original unit selected by the buyer.
    @Column(length = 20)
    private String buyerRequestedUnit;

    // Price per farmer's listing unit.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(length = 30)
    private String priceUnit;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RequestStatus status = RequestStatus.REQUESTED;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum RequestStatus {
        REQUESTED,
        ACCEPTED,
        DISPATCHED,
        COMPLETED,
        REJECTED,
        CANCELLED
    }

    public PurchaseRequest() {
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

    public void setBuyerRequestedQuantity(BigDecimal buyerRequestedQuantity) {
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
        return priceUnit != null ? priceUnit : produce.getUnit();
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

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
