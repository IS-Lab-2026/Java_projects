
package sarurasoko.service;

import sarurasoko.entity.Produce;
import sarurasoko.entity.FutureHarvestBooking;
import sarurasoko.entity.FutureHarvestBooking.BookingStatus;
import sarurasoko.entity.User;

import sarurasoko.repository.ProduceRepository;
import sarurasoko.repository.FutureHarvestBookingRepository;
import sarurasoko.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class FutureHarvestBookingService {

    private final FutureHarvestBookingRepository bookingRepository;
    private final ProduceRepository produceRepository;
    private final UserRepository userRepository;

    private static final int QUANTITY_SCALE = 8;

    private static final List<BookingStatus> COMMITTED_STATUSES =
            List.of(BookingStatus.ACCEPTED, BookingStatus.FULFILLED);

    public FutureHarvestBookingService(
            FutureHarvestBookingRepository bookingRepository,
            ProduceRepository produceRepository,
            UserRepository userRepository) {

        this.bookingRepository = bookingRepository;
        this.produceRepository = produceRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public FutureHarvestBooking createBooking(
            Long produceId,
            BigDecimal buyerQuantity,
            String buyerUnit,
            String buyerEmail) {

        if (buyerQuantity == null ||
                buyerQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Please enter a valid booking quantity.");
        }

        User buyer = userRepository.findByEmail(buyerEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Buyer account not found."));

        if (buyer.getRole() != User.Role.BUYER) {
            throw new IllegalArgumentException(
                    "Only registered buyers can book future harvests.");
        }

        Produce produce = produceRepository.findByIdForUpdate(produceId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found."));

        if (produce.getListingType() != Produce.ListingType.EXPECTED_HARVEST) {
            throw new IllegalArgumentException(
                    "This listing is not an expected future harvest.");
        }

        if (produce.getHarvestDate() == null ||
                !produce.getHarvestDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "This harvest is no longer accepting new bookings.");
        }

        UnitDefinition listingUnit = getUnitDefinition(produce.getUnit());
        UnitDefinition priceUnit = getUnitDefinition(produce.getPriceUnit());
        UnitDefinition requestedUnit = getUnitDefinition(buyerUnit);

        if (!listingUnit.family().equals(requestedUnit.family()) ||
                !priceUnit.family().equals(requestedUnit.family())) {
            throw new IllegalArgumentException(
                    "The selected unit is incompatible with this product.");
        }

        BigDecimal convertedQuantity = buyerQuantity
                .multiply(requestedUnit.factor())
                .divide(
                        listingUnit.factor(),
                        QUANTITY_SCALE,
                        RoundingMode.HALF_UP);

        if (convertedQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "The requested quantity is too small to process.");
        }

        BigDecimal committedQuantity =
                bookingRepository.getTotalCommittedQuantity(
                        produceId, COMMITTED_STATUSES);

        BigDecimal remainingQuantity =
                produce.getQuantity().subtract(committedQuantity);

        if (convertedQuantity.compareTo(remainingQuantity) > 0) {
            throw new IllegalArgumentException(
                    "Requested quantity exceeds the remaining expected harvest. " +
                    "Remaining: " + remainingQuantity + " " + produce.getUnit());
        }

        BigDecimal listedPrice = produce.getPrice();

        if (listedPrice == null ||
                listedPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "This product does not have a valid listed price.");
        }

        BigDecimal priceQuantity = buyerQuantity
                .multiply(requestedUnit.factor())
                .divide(
                        priceUnit.factor(),
                        QUANTITY_SCALE,
                        RoundingMode.HALF_UP);

        BigDecimal totalPrice = priceQuantity
                .multiply(listedPrice)
                .setScale(2, RoundingMode.HALF_UP);

        FutureHarvestBooking booking = new FutureHarvestBooking();

        booking.setProduce(produce);
        booking.setBuyer(buyer);

        booking.setRequestedQuantity(convertedQuantity);

        booking.setBuyerRequestedQuantity(buyerQuantity);
        booking.setBuyerRequestedUnit(requestedUnit.name());

        booking.setUnitPrice(listedPrice);
        booking.setPriceUnit(priceUnit.name());
        booking.setTotalPrice(totalPrice);
        booking.setCurrency(produce.getCurrency());

        booking.setExpectedHarvestDate(produce.getHarvestDate());
        booking.setStatus(BookingStatus.REQUESTED);

        return bookingRepository.save(booking);
    }

    @Transactional
    public void acceptBooking(Long bookingId, String farmerEmail) {

        FutureHarvestBooking booking =
                bookingRepository.findByIdForUpdate(bookingId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Future harvest booking not found."));

        Produce produce = produceRepository.findByIdForUpdate(
                        booking.getProduce().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found."));

        if (!produce.getFarmer().getEmail().equals(farmerEmail)) {
            throw new IllegalArgumentException(
                    "You are not authorized to manage this booking.");
        }

        if (booking.getStatus() != BookingStatus.REQUESTED) {
            throw new IllegalArgumentException(
                    "This booking has already been processed.");
        }

        if (produce.getListingType() != Produce.ListingType.EXPECTED_HARVEST) {
            throw new IllegalArgumentException(
                    "This listing is no longer marked as an expected harvest.");
        }

        BigDecimal committedQuantity =
                bookingRepository.getTotalCommittedQuantity(
                        produce.getId(), COMMITTED_STATUSES);

        BigDecimal newCommittedTotal =
                committedQuantity.add(booking.getRequestedQuantity());

        if (newCommittedTotal.compareTo(produce.getQuantity()) > 0) {
            BigDecimal remaining =
                    produce.getQuantity().subtract(committedQuantity);

            throw new IllegalArgumentException(
                    "Insufficient expected harvest quantity. Only " +
                    remaining + " " + produce.getUnit() + " remains available.");
        }

        booking.setStatus(BookingStatus.ACCEPTED);
        bookingRepository.save(booking);
    }

    @Transactional
    public void rejectBooking(Long bookingId, String farmerEmail) {

        FutureHarvestBooking booking =
                bookingRepository.findByIdForUpdate(bookingId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Future harvest booking not found."));

        Produce produce = produceRepository.findByIdForUpdate(
                        booking.getProduce().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found."));

        if (!produce.getFarmer().getEmail().equals(farmerEmail)) {
            throw new IllegalArgumentException(
                    "You are not authorized to manage this booking.");
        }

        if (booking.getStatus() != BookingStatus.REQUESTED) {
            throw new IllegalArgumentException(
                    "This booking has already been processed.");
        }

        booking.setStatus(BookingStatus.REJECTED);
        bookingRepository.save(booking);
    }

    @Transactional
    public void fulfillBooking(Long bookingId, String farmerEmail) {

        FutureHarvestBooking booking =
                bookingRepository.findByIdForUpdate(bookingId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Future harvest booking not found."));

        Produce produce = produceRepository.findByIdForUpdate(
                        booking.getProduce().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found."));

        if (!produce.getFarmer().getEmail().equals(farmerEmail)) {
            throw new IllegalArgumentException(
                    "You are not authorized to manage this booking.");
        }

        if (booking.getStatus() != BookingStatus.ACCEPTED) {
            throw new IllegalArgumentException(
                    "Only accepted bookings can be marked as fulfilled.");
        }

        if (produce.getListingType() != Produce.ListingType.AVAILABLE) {
            throw new IllegalArgumentException(
                    "Mark the harvest as available before fulfilling this booking.");
        }

        booking.setStatus(BookingStatus.FULFILLED);
        bookingRepository.save(booking);
    }

    private UnitDefinition getUnitDefinition(String unit) {

        if (unit == null) {
            throw new IllegalArgumentException(
                    "Please select a measurement unit.");
        }

        return switch (unit.trim().toLowerCase()) {

            case "grams", "gram", "g" ->
                    new UnitDefinition("WEIGHT", "Grams", BigDecimal.ONE);

            case "kilograms", "kilogram", "kg" ->
                    new UnitDefinition("WEIGHT", "Kilograms",
                            new BigDecimal("1000"));

            case "tonnes", "tonne", "metric tonnes", "t" ->
                    new UnitDefinition("WEIGHT", "Tonnes",
                            new BigDecimal("1000000"));

            case "millilitres", "millilitre", "ml" ->
                    new UnitDefinition("VOLUME", "Millilitres", BigDecimal.ONE);

            case "litres", "litre", "l" ->
                    new UnitDefinition("VOLUME", "Litres",
                            new BigDecimal("1000"));

            case "pieces", "piece" ->
                    new UnitDefinition("COUNT", "Pieces", BigDecimal.ONE);

            default -> throw new IllegalArgumentException(
                    "This measurement unit is not supported: " + unit);
        };
    }

    private record UnitDefinition(
            String family,
            String name,
            BigDecimal factor) {
    }
}
