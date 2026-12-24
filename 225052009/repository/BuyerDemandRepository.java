package sarurasoko.repository;

import sarurasoko.entity.BuyerDemand;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BuyerDemandRepository extends JpaRepository<BuyerDemand, Long> {

    List<BuyerDemand> findByStatusOrderByCreatedAtDesc(
            BuyerDemand.DemandStatus status
    );

    List<BuyerDemand> findByBuyer_EmailOrderByCreatedAtDesc(
            String email
    );

    List<BuyerDemand> findByBuyer_EmailAndStatusOrderByCreatedAtDesc(
            String email,
            BuyerDemand.DemandStatus status
    );
    // Lock a demand while accepting farmer supply responses.
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("""
        SELECT demand
        FROM BuyerDemand demand
        WHERE demand.id = :demandId
        """)
Optional<BuyerDemand> findByIdForUpdate(
        @Param("demandId") Long demandId);
}
