
package sarurasoko.repository;

import sarurasoko.entity.PurchaseRequest;
import sarurasoko.entity.PurchaseRequest.RequestStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseRequestRepository
        extends JpaRepository<PurchaseRequest, Long> {

    // Retrieve a buyer's purchase requests with produce and farmer information.
    @EntityGraph(attributePaths = {"produce", "produce.farmer"})
    List<PurchaseRequest> findByBuyer_EmailOrderByCreatedAtDesc(
            String email);

    // Retrieve purchase requests received by a farmer.
    List<PurchaseRequest> findByProduce_Farmer_EmailOrderByCreatedAtDesc(
            String email);

    // Calculate total stock committed to ordinary purchase orders.
    @Query("""
            SELECT COALESCE(SUM(request.requestedQuantity), 0)
            FROM PurchaseRequest request
            WHERE request.produce.id = :produceId
            AND request.status IN :statuses
            """)
    BigDecimal getTotalRequestedQuantityByStatuses(
            @Param("produceId") Long produceId,
            @Param("statuses") List<RequestStatus> statuses);

    boolean existsByProduce_Id(Long produceId);

    // Retrieve one order together with its buyer, produce and farmer.
    @EntityGraph(attributePaths = {
            "buyer",
            "produce",
            "produce.farmer"
    })
    @Query("""
            SELECT request
            FROM PurchaseRequest request
            WHERE request.id = :id
            """)
    Optional<PurchaseRequest> findWithDetailsById(
            @Param("id") Long id);

    // Lock a purchase request before processing it.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT request
            FROM PurchaseRequest request
            WHERE request.id = :requestId
            """)
    Optional<PurchaseRequest> findByIdForUpdate(
            @Param("requestId") Long requestId);
}
