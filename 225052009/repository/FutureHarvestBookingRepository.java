
package sarurasoko.repository;

import sarurasoko.entity.FutureHarvestBooking;
import sarurasoko.entity.FutureHarvestBooking.BookingStatus;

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
public interface FutureHarvestBookingRepository
        extends JpaRepository<FutureHarvestBooking, Long> {
            boolean existsByProduce_Id(Long produceId);

    // Retrieve a buyer's future harvest bookings.
    @EntityGraph(attributePaths = {"produce", "produce.farmer"})
    List<FutureHarvestBooking>
    findByBuyer_EmailOrderByCreatedAtDesc(String email);

    // Retrieve bookings received by a farmer.
    @EntityGraph(attributePaths = {"buyer", "produce"})
    List<FutureHarvestBooking>
    findByProduce_Farmer_EmailOrderByCreatedAtDesc(String email);

    // Calculate quantities already committed to accepted or fulfilled bookings.
    @Query("""
            SELECT COALESCE(SUM(booking.requestedQuantity), 0)
            FROM FutureHarvestBooking booking
            WHERE booking.produce.id = :produceId
            AND booking.status IN :statuses
            """)
    BigDecimal getTotalCommittedQuantity(
            @Param("produceId") Long produceId,
            @Param("statuses") List<BookingStatus> statuses);

    // Retrieve a booking together with its buyer and produce information.
    @EntityGraph(attributePaths = {
            "buyer",
            "produce",
            "produce.farmer"
    })
    @Query("""
            SELECT booking
            FROM FutureHarvestBooking booking
            WHERE booking.id = :id
            """)
    Optional<FutureHarvestBooking> findWithDetailsById(
            @Param("id") Long id);

    // Lock a booking before accepting or rejecting it.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT booking
            FROM FutureHarvestBooking booking
            WHERE booking.id = :bookingId
            """)
    Optional<FutureHarvestBooking> findByIdForUpdate(
            @Param("bookingId") Long bookingId);
}
