
package sarurasoko.service;

import sarurasoko.entity.Produce;
import sarurasoko.entity.PurchaseRequest;
import sarurasoko.entity.User;
import sarurasoko.entity.FutureHarvestBooking;
import sarurasoko.entity.Notification;

import sarurasoko.repository.ProduceRepository;
import sarurasoko.repository.PurchaseRequestRepository;
import sarurasoko.repository.UserRepository;
import sarurasoko.repository.FutureHarvestBookingRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class PurchaseRequestService {

    private final PurchaseRequestRepository purchaseRequestRepository;
    private final ProduceRepository produceRepository;
    private final UserRepository userRepository;
    private final FutureHarvestBookingRepository futureHarvestBookingRepository;
    private final NotificationService notificationService;

    private static final int QUANTITY_SCALE = 8;

    private static final List<PurchaseRequest.RequestStatus> COMMITTED_ORDER_STATUSES =
            List.of(
                    PurchaseRequest.RequestStatus.ACCEPTED,
                    PurchaseRequest.RequestStatus.DISPATCHED,
                    PurchaseRequest.RequestStatus.COMPLETED
            );

    public PurchaseRequestService(
            PurchaseRequestRepository purchaseRequestRepository,
            ProduceRepository produceRepository,
            UserRepository userRepository,
            FutureHarvestBookingRepository futureHarvestBookingRepository,
            NotificationService notificationService) {

        this.purchaseRequestRepository = purchaseRequestRepository;
        this.produceRepository = produceRepository;
        this.userRepository = userRepository;
        this.futureHarvestBookingRepository = futureHarvestBookingRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public PurchaseRequest createRequest(
            Long produceId,
            BigDecimal buyerQuantity,
            String buyerUnit,
            String buyerEmail) {

        if (buyerQuantity == null ||
                buyerQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Please enter a valid purchase quantity.");
        }

        User buyer = userRepository.findByEmail(buyerEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Buyer account not found."));

        if (buyer.getRole() != User.Role.BUYER) {
            throw new IllegalArgumentException(
                    "Only registered buyers can submit purchase requests.");
        }

        Produce produce = produceRepository.findByIdForUpdate(produceId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found."));

        if (produce.getListingType()
                == Produce.ListingType.EXPECTED_HARVEST) {
            throw new IllegalArgumentException(
                    "This produce is an expected future harvest and is not yet available for purchase.");
        }

        UnitDefinition listingUnit = getUnitDefinition(produce.getUnit());
        UnitDefinition priceUnit = getUnitDefinition(produce.getPriceUnit());
        UnitDefinition requestedUnit = getUnitDefinition(buyerUnit);

        if (!listingUnit.family().equals(requestedUnit.family()) ||
                !priceUnit.family().equals(requestedUnit.family())) {
            throw new IllegalArgumentException(
                    "The selected unit is incompatible with this product. " +
                    "Please choose a unit from the same measurement category.");
        }

        BigDecimal convertedQuantity = buyerQuantity
                .multiply(requestedUnit.factor())
                .divide(
                        listingUnit.factor(),
                        QUANTITY_SCALE,
                        RoundingMode.HALF_UP
                );

        if (convertedQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "The requested quantity is too small to process.");
        }

        BigDecimal committedOrderQuantity =
                purchaseRequestRepository.getTotalRequestedQuantityByStatuses(
                        produceId,
                        COMMITTED_ORDER_STATUSES);

        BigDecimal committedBookingQuantity =
                futureHarvestBookingRepository.getTotalCommittedQuantity(
                        produceId,
                        List.of(
                                FutureHarvestBooking.BookingStatus.ACCEPTED,
                                FutureHarvestBooking.BookingStatus.FULFILLED
                        ));

        BigDecimal availableQuantity = produce.getQuantity()
                .subtract(committedOrderQuantity)
                .subtract(committedBookingQuantity);

        if (convertedQuantity.compareTo(availableQuantity) > 0) {
            throw new IllegalArgumentException(
                    "Requested quantity exceeds available stock. " +
                    "Available: " + availableQuantity + " " +
                    produce.getUnit());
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
                        RoundingMode.HALF_UP
                );

        BigDecimal totalPrice = priceQuantity
                .multiply(listedPrice)
                .setScale(2, RoundingMode.HALF_UP);

        PurchaseRequest request = new PurchaseRequest();

        request.setProduce(produce);
        request.setBuyer(buyer);
        request.setRequestedQuantity(convertedQuantity);
        request.setBuyerRequestedQuantity(buyerQuantity);
        request.setBuyerRequestedUnit(requestedUnit.name());
        request.setUnitPrice(listedPrice);
        request.setPriceUnit(priceUnit.name());
        request.setTotalPrice(totalPrice);
        request.setStatus(PurchaseRequest.RequestStatus.REQUESTED);

        PurchaseRequest savedRequest =
                purchaseRequestRepository.save(request);

        // Notify the farmer that a buyer has submitted an order.
        notificationService.createNotification(
                produce.getFarmer().getEmail(),
                "New purchase request",
                buyer.getFullName()
                        + " submitted a purchase request for "
                        + produce.getProductName() + ".",
                Notification.NotificationType.ORDER_UPDATE,
                savedRequest.getId(),
                "PURCHASE_REQUEST"
        );

        return savedRequest;
    }

    @Transactional
    public void acceptRequest(Long requestId, String farmerEmail) {

        PurchaseRequest request = getLockedRequest(requestId);

        Produce produce = getLockedProduce(request);

        verifyFarmerOwnership(produce, farmerEmail);

        if (request.getStatus() != PurchaseRequest.RequestStatus.REQUESTED) {
            throw new IllegalArgumentException(
                    "This request has already been processed.");
        }

        if (produce.getListingType()
                == Produce.ListingType.EXPECTED_HARVEST) {
            throw new IllegalArgumentException(
                    "This produce is still marked as an expected harvest and cannot be accepted for immediate purchase.");
        }

        BigDecimal committedOrderQuantity =
                purchaseRequestRepository.getTotalRequestedQuantityByStatuses(
                        produce.getId(),
                        COMMITTED_ORDER_STATUSES);

        BigDecimal committedBookingQuantity =
                futureHarvestBookingRepository.getTotalCommittedQuantity(
                        produce.getId(),
                        List.of(
                                FutureHarvestBooking.BookingStatus.ACCEPTED,
                                FutureHarvestBooking.BookingStatus.FULFILLED
                        ));

        BigDecimal available = produce.getQuantity()
                .subtract(committedOrderQuantity)
                .subtract(committedBookingQuantity);

        if (request.getRequestedQuantity().compareTo(available) > 0) {
            throw new IllegalArgumentException(
                    "Insufficient stock. Only " + available + " "
                            + produce.getUnit() + " remains available.");
        }

        request.setStatus(PurchaseRequest.RequestStatus.ACCEPTED);
        purchaseRequestRepository.save(request);

        notificationService.createNotification(
                request.getBuyer().getEmail(),
                "Purchase request accepted",
                "The farmer has accepted your purchase request for "
                        + produce.getProductName() + ".",
                Notification.NotificationType.ORDER_UPDATE,
                request.getId(),
                "PURCHASE_REQUEST"
        );
    }

    @Transactional
    public void rejectRequest(Long requestId, String farmerEmail) {

        PurchaseRequest request = getLockedRequest(requestId);

        Produce produce = getLockedProduce(request);

        verifyFarmerOwnership(produce, farmerEmail);

        if (request.getStatus() != PurchaseRequest.RequestStatus.REQUESTED) {
            throw new IllegalArgumentException(
                    "This request has already been processed.");
        }

        request.setStatus(PurchaseRequest.RequestStatus.REJECTED);
        purchaseRequestRepository.save(request);

        notificationService.createNotification(
                request.getBuyer().getEmail(),
                "Purchase request rejected",
                "The farmer has rejected your purchase request for "
                        + produce.getProductName() + ".",
                Notification.NotificationType.ORDER_UPDATE,
                request.getId(),
                "PURCHASE_REQUEST"
        );
    }

    @Transactional
    public void dispatchRequest(Long requestId, String farmerEmail) {

        PurchaseRequest request = getLockedRequest(requestId);

        Produce produce = getLockedProduce(request);

        verifyFarmerOwnership(produce, farmerEmail);

        if (request.getStatus() != PurchaseRequest.RequestStatus.ACCEPTED) {
            throw new IllegalArgumentException(
                    "Only accepted orders can be dispatched.");
        }

        request.setStatus(PurchaseRequest.RequestStatus.DISPATCHED);
        purchaseRequestRepository.save(request);

        notificationService.createNotification(
                request.getBuyer().getEmail(),
                "Your order has been dispatched",
                "The farmer has dispatched your order for "
                        + produce.getProductName()
                        + ". Please confirm receipt when you receive it.",
                Notification.NotificationType.ORDER_UPDATE,
                request.getId(),
                "PURCHASE_REQUEST"
        );
    }

    @Transactional
    public void completeRequest(Long requestId, String buyerEmail) {

        PurchaseRequest request = getLockedRequest(requestId);

        if (!request.getBuyer().getEmail().equals(buyerEmail)) {
            throw new IllegalArgumentException(
                    "You are not authorized to confirm this order.");
        }

        if (request.getStatus() != PurchaseRequest.RequestStatus.DISPATCHED) {
            throw new IllegalArgumentException(
                    "Only dispatched orders can be marked as completed.");
        }

        request.setStatus(PurchaseRequest.RequestStatus.COMPLETED);
        purchaseRequestRepository.save(request);

        notificationService.createNotification(
                request.getProduce().getFarmer().getEmail(),
                "Order completed",
                "The buyer has confirmed receipt of the order for "
                        + request.getProduce().getProductName() + ".",
                Notification.NotificationType.ORDER_UPDATE,
                request.getId(),
                "PURCHASE_REQUEST"
        );
    }

    private PurchaseRequest getLockedRequest(Long requestId) {

        return purchaseRequestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Purchase request not found."));
    }

    private Produce getLockedProduce(PurchaseRequest request) {

        return produceRepository.findByIdForUpdate(
                        request.getProduce().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found."));
    }

    private void verifyFarmerOwnership(
            Produce produce,
            String farmerEmail) {

        if (!produce.getFarmer().getEmail().equals(farmerEmail)) {
            throw new IllegalArgumentException(
                    "You are not authorized to manage this request.");
        }
    }

    private UnitDefinition getUnitDefinition(String unit) {

        if (unit == null) {
            throw new IllegalArgumentException(
                    "Please select a measurement unit.");
        }

        return switch (unit.trim().toLowerCase()) {

            case "grams", "gram", "g" ->
                    new UnitDefinition("WEIGHT", "Grams",
                            BigDecimal.ONE);

            case "kilograms", "kilogram", "kg" ->
                    new UnitDefinition("WEIGHT", "Kilograms",
                            new BigDecimal("1000"));

            case "tonnes", "tonne", "metric tonnes", "t" ->
                    new UnitDefinition("WEIGHT", "Tonnes",
                            new BigDecimal("1000000"));

            case "millilitres", "millilitre", "ml" ->
                    new UnitDefinition("VOLUME", "Millilitres",
                            BigDecimal.ONE);

            case "litres", "litre", "l" ->
                    new UnitDefinition("VOLUME", "Litres",
                            new BigDecimal("1000"));

            case "pieces", "piece" ->
                    new UnitDefinition("COUNT", "Pieces",
                            BigDecimal.ONE);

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
