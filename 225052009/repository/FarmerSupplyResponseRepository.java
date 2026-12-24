
package sarurasoko.repository;

import sarurasoko.entity.FarmerSupplyResponse;
import sarurasoko.entity.FarmerSupplyResponse.ResponseStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FarmerSupplyResponseRepository
        extends JpaRepository<FarmerSupplyResponse, Long> {

    // Responses received for a buyer's demand.
    @EntityGraph(attributePaths = {"farmer", "produce", "demand"})
    List<FarmerSupplyResponse> findByDemand_IdOrderByCreatedAtDesc(
            Long demandId);

    // Responses submitted by a particular farmer.
 @EntityGraph(attributePaths = {
        "farmer",
        "produce",
        "demand",
        "demand.buyer"
})
List<FarmerSupplyResponse> findByFarmer_EmailOrderByCreatedAtDesc(String email);


// Check whether an active response already exists for a produce listing.
boolean existsByDemand_IdAndProduce_IdAndStatusIn(
        Long demandId,
        Long produceId,
        List<ResponseStatus> statuses);

// Check whether this farmer already has an active response to the demand.
boolean existsByDemand_IdAndFarmer_IdAndStatusIn(
        Long demandId,
        Long farmerId,
        List<ResponseStatus> statuses);

    // Calculate the total quantity of accepted farmer responses.
    @Query("""
            SELECT COALESCE(SUM(response.normalizedQuantity), 0)
            FROM FarmerSupplyResponse response
            WHERE response.demand.id = :demandId
            AND response.status = :status
            """)
    BigDecimal getTotalAcceptedQuantity(
            @Param("demandId") Long demandId,
            @Param("status") ResponseStatus status);

    // Retrieve accepted responses with harvest dates later than a given date.
    boolean existsByDemand_IdAndStatusAndExpectedHarvestDateAfter(
            Long demandId,
            ResponseStatus status,
            LocalDate date);

    // Retrieve one response with all related information.
    @EntityGraph(attributePaths = {
            "demand",
            "demand.buyer",
            "farmer",
            "produce"
    })
    @Query("""
            SELECT response
            FROM FarmerSupplyResponse response
            WHERE response.id = :id
            """)
    Optional<FarmerSupplyResponse> findWithDetailsById(
            @Param("id") Long id);

    // Lock a response before accepting, rejecting or withdrawing it.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT response
            FROM FarmerSupplyResponse response
            WHERE response.id = :responseId
            """)
    Optional<FarmerSupplyResponse> findByIdForUpdate(
            @Param("responseId") Long responseId);
}
