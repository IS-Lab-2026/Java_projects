
package sarurasoko.repository;

import sarurasoko.entity.Produce;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface ProduceRepository extends JpaRepository<Produce, Long> {

    List<Produce> findByFarmerId(Long farmerId);

    Optional<Produce> findByIdAndFarmer_Email(
            Long id, String email);

    void deleteByIdAndFarmer_Email(Long id, String email);

    List<Produce> findByFarmer_Email(String email);

    // Retrieve only a farmer's expected harvest listings.
    List<Produce> findByFarmer_EmailAndListingTypeOrderByHarvestDateAsc(
            String email,
            Produce.ListingType listingType);

    // Retrieve all produce listings for the buyer marketplace.
    List<Produce> findAllByOrderByCreatedAtDesc();

    // Search produce by product name.
    List<Produce> findByProductNameContainingIgnoreCaseOrderByCreatedAtDesc(
            String keyword);

    // Filter produce by category.
    List<Produce> findByCategoryIgnoreCaseOrderByCreatedAtDesc(
            String category);

    // Lock a product while processing a purchase request.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Produce p WHERE p.id = :id")
    Optional<Produce> findByIdForUpdate(
            @Param("id") Long id);
}
