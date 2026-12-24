
package sarurasoko.service;

import sarurasoko.entity.Produce;
import sarurasoko.entity.User;
import sarurasoko.entity.FutureHarvestBooking;
import sarurasoko.entity.PurchaseRequest;

import sarurasoko.repository.ProduceRepository;
import sarurasoko.repository.UserRepository;
import sarurasoko.repository.PurchaseRequestRepository;
import sarurasoko.repository.FutureHarvestBookingRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class ProduceService {

    private final ProduceRepository produceRepository;
    private final UserRepository userRepository;
    private final PurchaseRequestRepository purchaseRequestRepository;
    private final FutureHarvestBookingRepository futureHarvestBookingRepository;

    private static final List<PurchaseRequest.RequestStatus> COMMITTED_ORDER_STATUSES =
            List.of(
                    PurchaseRequest.RequestStatus.ACCEPTED,
                    PurchaseRequest.RequestStatus.DISPATCHED,
                    PurchaseRequest.RequestStatus.COMPLETED
            );

    public ProduceService(
            ProduceRepository produceRepository,
            UserRepository userRepository,
            PurchaseRequestRepository purchaseRequestRepository,
            FutureHarvestBookingRepository futureHarvestBookingRepository) {

        this.produceRepository = produceRepository;
        this.userRepository = userRepository;
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.futureHarvestBookingRepository = futureHarvestBookingRepository;
    }

    @Transactional
    public Produce addProduce(Produce produce, String farmerEmail) {

        User farmer = userRepository.findByEmail(farmerEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Farmer account not found."));

        if (farmer.getRole() != User.Role.FARMER) {
            throw new IllegalArgumentException(
                    "Only registered farmers can publish produce.");
        }

        validateHarvestDate(produce);
        produce.setFarmer(farmer);

        return produceRepository.save(produce);
    }

    @Transactional
    public Produce updateProduce(
            Long id,
            Produce updatedProduce,
            String farmerEmail) {

        Produce existingProduce = produceRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product not found or you do not own this product."));

        if (!existingProduce.getFarmer().getEmail().equals(farmerEmail)) {
            throw new IllegalArgumentException(
                    "Product not found or you do not own this product.");
        }

        validateHarvestDate(updatedProduce);

        // Preserve purchase history when changing listing type.
        if (updatedProduce.getListingType()
                == Produce.ListingType.EXPECTED_HARVEST
                && existingProduce.getListingType()
                != Produce.ListingType.EXPECTED_HARVEST
                && purchaseRequestRepository.existsByProduce_Id(id)) {

            throw new IllegalArgumentException(
                    "This listing has purchase request history and cannot be changed to an expected harvest listing.");
        }

        // Calculate all ordinary orders that still commit stock.
        BigDecimal committedOrderQuantity =
                purchaseRequestRepository.getTotalRequestedQuantityByStatuses(
                        id,
                        COMMITTED_ORDER_STATUSES);

        // Calculate accepted and fulfilled future booking commitments.
        BigDecimal committedBookingQuantity =
                futureHarvestBookingRepository.getTotalCommittedQuantity(
                        id,
                        List.of(
                                FutureHarvestBooking.BookingStatus.ACCEPTED,
                                FutureHarvestBooking.BookingStatus.FULFILLED
                        ));

        BigDecimal committedQuantity =
                committedOrderQuantity.add(committedBookingQuantity);

        // Never allow the listing quantity to fall below committed stock.
        if (updatedProduce.getQuantity() == null ||
                updatedProduce.getQuantity().compareTo(committedQuantity) < 0) {

            throw new IllegalArgumentException(
                    "You cannot reduce the listing quantity below the total already committed to buyers. " +
                    "Committed quantity: " + committedQuantity + " " +
                    existingProduce.getUnit());
        }

        // Protect the harvest date after future bookings are committed.
        if (committedBookingQuantity.compareTo(BigDecimal.ZERO) > 0 &&
                !Objects.equals(
                        existingProduce.getHarvestDate(),
                        updatedProduce.getHarvestDate())) {

            throw new IllegalArgumentException(
                    "You cannot change the expected harvest date after accepting future bookings.");
        }

        // Protect the stock unit after any buyer commits stock.
        if (committedQuantity.compareTo(BigDecimal.ZERO) > 0 &&
                !Objects.equals(
                        existingProduce.getUnit(),
                        updatedProduce.getUnit())) {

            throw new IllegalArgumentException(
                    "You cannot change the stock measurement unit after buyers have committed stock.");
        }

        existingProduce.setProductName(updatedProduce.getProductName());
        existingProduce.setCategory(updatedProduce.getCategory());
        existingProduce.setQuantity(updatedProduce.getQuantity());
        existingProduce.setUnit(updatedProduce.getUnit());
        existingProduce.setPriceUnit(updatedProduce.getPriceUnit());
        existingProduce.setPrice(updatedProduce.getPrice());
        existingProduce.setLocation(updatedProduce.getLocation());
        existingProduce.setHarvestDate(updatedProduce.getHarvestDate());
        existingProduce.setDescription(updatedProduce.getDescription());
        existingProduce.setListingType(updatedProduce.getListingType());

        return produceRepository.save(existingProduce);
    }

    private void validateHarvestDate(Produce produce) {

        if (produce.getListingType()
                == Produce.ListingType.EXPECTED_HARVEST) {

            if (produce.getHarvestDate() == null) {
                throw new IllegalArgumentException(
                        "Please provide the expected harvest date for future harvest listings.");
            }

            if (!produce.getHarvestDate().isAfter(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "The expected harvest date must be a future date.");
            }
        }
    }

    @Transactional
    public void deleteProduce(Long id, String farmerEmail) {

        Produce existingProduce = produceRepository
                .findByIdAndFarmer_Email(id, farmerEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product not found or you do not own this product."));

        // Preserve listings that have future-booking history.
        if (futureHarvestBookingRepository.existsByProduce_Id(id)) {
            throw new IllegalArgumentException(
                    "This listing cannot be deleted because it has future-booking history.");
        }

        // Preserve listings that have ordinary purchase-request history.
        if (purchaseRequestRepository.existsByProduce_Id(id)) {
            throw new IllegalArgumentException(
                    "This listing cannot be deleted because it has purchase-request history.");
        }

        produceRepository.delete(existingProduce);
    }
}
