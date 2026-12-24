
package sarurasoko.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sarurasoko.entity.BuyerDemand;
import sarurasoko.entity.FarmerSupplyResponse;
import sarurasoko.entity.FarmerSupplyResponse.ResponseStatus;
import sarurasoko.entity.Notification;
import sarurasoko.entity.User;

import sarurasoko.repository.BuyerDemandRepository;
import sarurasoko.repository.FarmerSupplyResponseRepository;
import sarurasoko.repository.UserRepository;

@Service
public class FarmerSupplyResponseService {

    private final FarmerSupplyResponseRepository responseRepository;
    private final BuyerDemandRepository demandRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    private static final int QUANTITY_SCALE = 8;

    private static final List<ResponseStatus> ACTIVE_RESPONSE_STATUSES =
            List.of(ResponseStatus.PENDING, ResponseStatus.ACCEPTED);

    public FarmerSupplyResponseService(
            FarmerSupplyResponseRepository responseRepository,
            BuyerDemandRepository demandRepository,
            UserRepository userRepository,
            NotificationService notificationService) {

        this.responseRepository = responseRepository;
        this.demandRepository = demandRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public FarmerSupplyResponse submitResponse(
            Long demandId,
            String productName,
            BigDecimal offeredQuantity,
            String unit,
            BigDecimal unitPrice,
            String priceUnit,
            LocalDate availabilityDate,
            String message,
            String farmerEmail) {

        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Please enter the product name.");
        }

        if (productName.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Product name cannot exceed 100 characters.");
        }

        if (offeredQuantity == null ||
                offeredQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Please enter a valid offered quantity.");
        }

        offeredQuantity = offeredQuantity.setScale(
                QUANTITY_SCALE,
                RoundingMode.HALF_UP
        );

        if (offeredQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Please enter a valid offered quantity.");
        }

        if (unitPrice == null ||
                unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Please enter a valid fixed price.");
        }

        unitPrice = unitPrice.setScale(2, RoundingMode.HALF_UP);

        if (unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "The fixed price must be greater than zero.");
        }

        if (unit == null || unit.trim().isEmpty() ||
                priceUnit == null || priceUnit.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select valid measurement units.");
        }

        if (availabilityDate == null ||
                availabilityDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Availability date must be today or a future date.");
        }

        if (message != null && message.length() > 500) {
            throw new IllegalArgumentException(
                    "Your message cannot exceed 500 characters.");
        }

        User farmer = userRepository.findByEmail(farmerEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Farmer account not found."));

        if (farmer.getRole() != User.Role.FARMER) {
            throw new IllegalArgumentException(
                    "Only registered farmers can respond to buyer demands.");
        }

        // Lock the demand while checking and submitting the response.
        BuyerDemand demand = demandRepository.findByIdForUpdate(demandId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Buyer demand not found."));

        if (demand.getStatus() != BuyerDemand.DemandStatus.OPEN) {
            throw new IllegalArgumentException(
                    "This buyer demand is no longer accepting responses.");
        }

        boolean alreadyResponded =
                responseRepository.existsByDemand_IdAndFarmer_IdAndStatusIn(
                        demandId,
                        farmer.getId(),
                        ACTIVE_RESPONSE_STATUSES
                );

        if (alreadyResponded) {
            throw new IllegalArgumentException(
                    "You have already submitted an active response to this buyer demand. " +
                    "Withdraw your pending response before submitting another one.");
        }

        // The farmer must offer the same product requested by the buyer.
        if (demand.getProductName() == null ||
                !demand.getProductName().trim()
                        .equalsIgnoreCase(productName.trim())) {
            throw new IllegalArgumentException(
                    "Your product name does not match the product requested by the buyer.");
        }

        // The offer must be available by the buyer's required date.
        if (demand.getRequiredDate() != null &&
                availabilityDate.isAfter(demand.getRequiredDate())) {
            throw new IllegalArgumentException(
                    "Your availability date is later than the buyer's required date.");
        }

        UnitDefinition demandUnit = getUnitDefinition(demand.getUnit());
        UnitDefinition offerUnit = getUnitDefinition(unit);
        UnitDefinition offerPriceUnit = getUnitDefinition(priceUnit);

        if (!demandUnit.family().equals(offerUnit.family()) ||
                !demandUnit.family().equals(offerPriceUnit.family())) {
            throw new IllegalArgumentException(
                    "Your measurement units are incompatible with the buyer's demand.");
        }

        // Convert the offered quantity into the common base measurement unit.
        BigDecimal normalizedOfferedQuantity = offeredQuantity
                .multiply(offerUnit.factor())
                .setScale(QUANTITY_SCALE, RoundingMode.HALF_UP);

        if (normalizedOfferedQuantity.compareTo(
                demand.getNormalizedQuantity()) > 0) {
            throw new IllegalArgumentException(
                    "Your offered quantity exceeds the buyer's total required quantity.");
        }

        // Convert the offered quantity into the farmer's selected price unit.
        BigDecimal priceQuantity = offeredQuantity
                .multiply(offerUnit.factor())
                .divide(
                        offerPriceUnit.factor(),
                        QUANTITY_SCALE,
                        RoundingMode.HALF_UP
                );

        BigDecimal totalPrice = priceQuantity
                .multiply(unitPrice)
                .setScale(2, RoundingMode.HALF_UP);

        FarmerSupplyResponse response = new FarmerSupplyResponse();

        response.setDemand(demand);
        response.setFarmer(farmer);
        response.setProduce(null);

        response.setProductName(demand.getProductName());
        response.setOfferedQuantity(offeredQuantity);
        response.setNormalizedQuantity(normalizedOfferedQuantity);
        response.setUnit(offerUnit.name());

        response.setUnitPrice(unitPrice);
        response.setPriceUnit(offerPriceUnit.name());
        response.setTotalPrice(totalPrice);

        response.setCurrency(demand.getCurrency());
        response.setExpectedHarvestDate(availabilityDate);
        response.setMessage(message);
        response.setStatus(ResponseStatus.PENDING);

        FarmerSupplyResponse savedResponse =
                responseRepository.save(response);

        // Notify the buyer about the new farmer offer.
        notificationService.createNotification(
                demand.getBuyer().getEmail(),
                "New Farmer Supply Offer",
                farmer.getFullName() + " has submitted a supply offer for your "
                        + demand.getProductName() + " demand.",
                Notification.NotificationType.NEW_SUPPLY_RESPONSE,
                savedResponse.getId(),
                "DEMAND_RESPONSE"
        );

        return savedResponse;
    }

    @Transactional(readOnly = true)
    public List<FarmerSupplyResponse> getFarmerResponses(String farmerEmail) {

        User farmer = userRepository.findByEmail(farmerEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Farmer account not found."));

        if (farmer.getRole() != User.Role.FARMER) {
            throw new IllegalArgumentException(
                    "Only registered farmers can view their supply responses.");
        }

        return responseRepository.findByFarmer_EmailOrderByCreatedAtDesc(
                farmerEmail
        );
    }

    @Transactional
    public void acceptResponse(Long responseId, String buyerEmail) {

        FarmerSupplyResponse response =
                responseRepository.findByIdForUpdate(responseId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Farmer supply response not found."));

        // Lock the demand to prevent simultaneous acceptances
        // from exceeding the buyer's requested quantity.
        BuyerDemand demand = demandRepository
                .findByIdForUpdate(response.getDemand().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Buyer demand not found."));

        User buyer = getBuyer(buyerEmail);

        if (!demand.getBuyer().getId().equals(buyer.getId())) {
            throw new IllegalArgumentException(
                    "You are not authorized to accept this response.");
        }

        if (demand.getStatus() != BuyerDemand.DemandStatus.OPEN) {
            throw new IllegalArgumentException(
                    "This demand is closed and cannot accept responses.");
        }

        if (response.getStatus() != ResponseStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending responses can be accepted.");
        }

        BigDecimal acceptedQuantity =
                responseRepository.getTotalAcceptedQuantity(
                        demand.getId(),
                        ResponseStatus.ACCEPTED
                );

        BigDecimal newTotalAccepted =
                acceptedQuantity.add(response.getNormalizedQuantity());

        if (newTotalAccepted.compareTo(demand.getNormalizedQuantity()) > 0) {
            throw new IllegalArgumentException(
                    "Accepting this response would exceed your requested quantity. "
                    + "The remaining quantity is "
                    + demand.getNormalizedQuantity().subtract(acceptedQuantity)
                    + " base units.");
        }

        response.setStatus(ResponseStatus.ACCEPTED);
        responseRepository.save(response);

        // Notify the farmer that the buyer accepted the offer.
        notificationService.createNotification(
                response.getFarmer().getEmail(),
                "Supply Offer Accepted",
                buyer.getFullName() + " has accepted your supply offer for "
                        + demand.getProductName() + ".",
                Notification.NotificationType.RESPONSE_ACCEPTED,
                response.getId(),
                "DEMAND_RESPONSE"
        );
    }

    @Transactional
    public void rejectResponse(Long responseId, String buyerEmail) {

        FarmerSupplyResponse response =
                responseRepository.findByIdForUpdate(responseId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Farmer supply response not found."));

        BuyerDemand demand = demandRepository
                .findById(response.getDemand().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Buyer demand not found."));

        User buyer = getBuyer(buyerEmail);

        if (!demand.getBuyer().getId().equals(buyer.getId())) {
            throw new IllegalArgumentException(
                    "You are not authorized to reject this response.");
        }

        if (response.getStatus() != ResponseStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending responses can be rejected.");
        }

        response.setStatus(ResponseStatus.REJECTED);
        responseRepository.save(response);

        // Notify the farmer that the buyer rejected the offer.
        notificationService.createNotification(
                response.getFarmer().getEmail(),
                "Supply Offer Not Accepted",
                buyer.getFullName() + " has not accepted your supply offer for "
                        + demand.getProductName() + ".",
                Notification.NotificationType.RESPONSE_REJECTED,
                response.getId(),
                "DEMAND_RESPONSE"
        );
    }

    @Transactional
    public void withdrawResponse(Long responseId, String farmerEmail) {

        FarmerSupplyResponse response =
                responseRepository.findByIdForUpdate(responseId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Farmer supply response not found."));

        User farmer = userRepository.findByEmail(farmerEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Farmer account not found."));

        if (farmer.getRole() != User.Role.FARMER ||
                !response.getFarmer().getId().equals(farmer.getId())) {

            throw new IllegalArgumentException(
                    "You are not authorized to withdraw this response.");
        }

        if (response.getStatus() != ResponseStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending responses can be withdrawn.");
        }

        response.setStatus(ResponseStatus.WITHDRAWN);
        responseRepository.save(response);
    }

    private User getBuyer(String buyerEmail) {

        User buyer = userRepository.findByEmail(buyerEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Buyer account not found."));

        if (buyer.getRole() != User.Role.BUYER) {
            throw new IllegalArgumentException(
                    "Only registered buyers can manage demand responses.");
        }

        return buyer;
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
