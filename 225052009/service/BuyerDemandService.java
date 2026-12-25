
package sarurasoko.service;

import sarurasoko.entity.BuyerDemand;
import sarurasoko.entity.FarmerSupplyResponse.ResponseStatus;
import sarurasoko.entity.Notification;
import sarurasoko.entity.User;

import sarurasoko.repository.BuyerDemandRepository;
import sarurasoko.repository.FarmerSupplyResponseRepository;
import sarurasoko.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class BuyerDemandService {

    private final BuyerDemandRepository buyerDemandRepository;
    private final UserRepository userRepository;
    private final FarmerSupplyResponseRepository responseRepository;
    private final NotificationService notificationService;

    private static final int QUANTITY_SCALE = 8;

    public BuyerDemandService(
            BuyerDemandRepository buyerDemandRepository,
            UserRepository userRepository,
            FarmerSupplyResponseRepository responseRepository,
            NotificationService notificationService) {

        this.buyerDemandRepository = buyerDemandRepository;
        this.userRepository = userRepository;
        this.responseRepository = responseRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public BuyerDemand createDemand(
            BuyerDemand demand,
            String buyerEmail) {

        User buyer = getBuyer(buyerEmail);

        validateDemand(demand);
        calculateNormalizedQuantity(demand);

        demand.setBuyer(buyer);
        demand.setStatus(BuyerDemand.DemandStatus.OPEN);

        BuyerDemand savedDemand =
                buyerDemandRepository.save(demand);

        // Notify all enabled farmers about the new buyer demand.
        List<User> farmers = userRepository.findByRoleAndEnabledTrue(
                User.Role.FARMER
        );

        for (User farmer : farmers) {

            notificationService.createNotification(
                    farmer.getEmail(),
                    "New Buyer Demand",
                    "A buyer has published a new demand for "
                            + savedDemand.getProductName()
                            + ". Check the demand to see whether you can supply it.",
                    Notification.NotificationType.NEW_BUYER_DEMAND,
                    savedDemand.getId(),
                    "BUYER_DEMAND"
            );
        }

        return savedDemand;
    }

    @Transactional
    public BuyerDemand updateDemand(
            Long demandId,
            BuyerDemand updatedDemand,
            String buyerEmail) {

        BuyerDemand existingDemand =
                buyerDemandRepository.findByIdForUpdate(demandId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Buyer demand not found."));

        verifyOwnership(existingDemand, buyerEmail);

        if (existingDemand.getStatus()
                != BuyerDemand.DemandStatus.OPEN) {

            throw new IllegalArgumentException(
                    "Only open demands can be updated.");
        }

        validateDemand(updatedDemand);
        calculateNormalizedQuantity(updatedDemand);

        BigDecimal acceptedQuantity =
                responseRepository.getTotalAcceptedQuantity(
                        demandId,
                        ResponseStatus.ACCEPTED);

        boolean hasAcceptedResponses =
                acceptedQuantity.compareTo(BigDecimal.ZERO) > 0;

        // Protect the quantities already accepted by farmers.
        if (updatedDemand.getNormalizedQuantity()
                .compareTo(acceptedQuantity) < 0) {

            throw new IllegalArgumentException(
                    "You cannot reduce the demand below the quantity "
                    + "already accepted by farmers. Accepted quantity: "
                    + acceptedQuantity + " base units.");
        }

        // Do not change the product or measurement unit
        // after farmers have accepted responses.
        if (hasAcceptedResponses &&
                (!existingDemand.getProductName().trim()
                        .equalsIgnoreCase(
                                updatedDemand.getProductName().trim()) ||
                 !existingDemand.getUnit().equalsIgnoreCase(
                        updatedDemand.getUnit()))) {

            throw new IllegalArgumentException(
                    "You cannot change the requested product or measurement "
                    + "unit after farmers have accepted responses.");
        }

        // Accepted expected-harvest responses must remain compatible
        // with the buyer's required delivery date.
        if (hasAcceptedResponses &&
                updatedDemand.getRequiredDate() != null &&
                responseRepository.existsByDemand_IdAndStatusAndExpectedHarvestDateAfter(
                        demandId,
                        ResponseStatus.ACCEPTED,
                        updatedDemand.getRequiredDate())) {

            throw new IllegalArgumentException(
                    "You cannot move the required delivery date earlier "
                    + "than an already accepted farmer's expected harvest.");
        }

        existingDemand.setProductName(updatedDemand.getProductName());
        existingDemand.setCategory(updatedDemand.getCategory());
        existingDemand.setQuantity(updatedDemand.getQuantity());
        existingDemand.setUnit(updatedDemand.getUnit());

        existingDemand.setNormalizedQuantity(
                updatedDemand.getNormalizedQuantity());

        existingDemand.setTargetPrice(updatedDemand.getTargetPrice());
        existingDemand.setPriceUnit(updatedDemand.getPriceUnit());
        existingDemand.setCurrency(updatedDemand.getCurrency());

        existingDemand.setDeliveryLocation(
                updatedDemand.getDeliveryLocation());

        existingDemand.setRequiredDate(updatedDemand.getRequiredDate());
        existingDemand.setDescription(updatedDemand.getDescription());

        return buyerDemandRepository.save(existingDemand);
    }

    @Transactional
    public void closeDemand(Long demandId, String buyerEmail) {

        BuyerDemand demand =
                buyerDemandRepository.findByIdForUpdate(demandId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Buyer demand not found."));

        verifyOwnership(demand, buyerEmail);

        if (demand.getStatus()
                != BuyerDemand.DemandStatus.OPEN) {

            throw new IllegalArgumentException(
                    "This demand is already closed.");
        }

        demand.setStatus(BuyerDemand.DemandStatus.CLOSED);

        buyerDemandRepository.save(demand);
    }

    private User getBuyer(String buyerEmail) {

        User buyer = userRepository.findByEmail(buyerEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Buyer account not found."));

        if (buyer.getRole() != User.Role.BUYER) {
            throw new IllegalArgumentException(
                    "Only registered buyers can publish demands.");
        }

        return buyer;
    }

    private void verifyOwnership(
            BuyerDemand demand,
            String buyerEmail) {

        User buyer = getBuyer(buyerEmail);

        if (!demand.getBuyer().getId().equals(buyer.getId())) {
            throw new IllegalArgumentException(
                    "You are not authorized to manage this demand.");
        }
    }

    private void validateDemand(BuyerDemand demand) {

        if (demand.getProductName() == null ||
                demand.getProductName().isBlank()) {

            throw new IllegalArgumentException(
                    "Product name is required.");
        }

        if (demand.getProductName().length() > 100) {
            throw new IllegalArgumentException(
                    "Product name cannot exceed 100 characters.");
        }

        if (demand.getCategory() != null &&
                demand.getCategory().length() > 100) {

            throw new IllegalArgumentException(
                    "Category cannot exceed 100 characters.");
        }

        if (demand.getQuantity() == null ||
                demand.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Please enter a valid required quantity.");
        }

        if (demand.getUnit() == null ||
                demand.getUnit().isBlank()) {

            throw new IllegalArgumentException(
                    "Measurement unit is required.");
        }

        if (demand.getTargetPrice() != null &&
                demand.getTargetPrice()
                        .compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Target price must be greater than zero.");
        }

        if (demand.getTargetPrice() != null &&
                (demand.getPriceUnit() == null ||
                        demand.getPriceUnit().isBlank())) {

            throw new IllegalArgumentException(
                    "Price unit is required when specifying a target price.");
        }

        if (demand.getCurrency() == null ||
                demand.getCurrency().isBlank()) {

            demand.setCurrency("RWF");
        }

        if (demand.getDeliveryLocation() == null ||
                demand.getDeliveryLocation().isBlank()) {

            throw new IllegalArgumentException(
                    "Delivery location is required.");
        }

        if (demand.getDeliveryLocation().length() > 150) {
            throw new IllegalArgumentException(
                    "Delivery location cannot exceed 150 characters.");
        }

        if (demand.getRequiredDate() != null &&
                demand.getRequiredDate().isBefore(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Required delivery date cannot be in the past.");
        }

        if (demand.getDescription() != null &&
                demand.getDescription().length() > 500) {

            throw new IllegalArgumentException(
                    "Description cannot exceed 500 characters.");
        }
    }

    private void calculateNormalizedQuantity(BuyerDemand demand) {

        UnitDefinition unit = getUnitDefinition(demand.getUnit());

        BigDecimal normalizedQuantity = demand.getQuantity()
                .multiply(unit.factor())
                .setScale(QUANTITY_SCALE, RoundingMode.HALF_UP);

        demand.setNormalizedQuantity(normalizedQuantity);
        demand.setUnit(unit.name());

        if (demand.getTargetPrice() != null) {

            if (demand.getPriceUnit() == null ||
                    demand.getPriceUnit().isBlank()) {

                throw new IllegalArgumentException(
                        "Please select a price unit.");
            }

            UnitDefinition priceUnit =
                    getUnitDefinition(demand.getPriceUnit());

            if (!unit.family().equals(priceUnit.family())) {
                throw new IllegalArgumentException(
                        "Price unit must belong to the same measurement category as the required quantity.");
            }

            demand.setPriceUnit(priceUnit.name());

        } else {
            demand.setPriceUnit(null);
        }
    }

    private UnitDefinition getUnitDefinition(String unit) {

        if (unit == null) {
            throw new IllegalArgumentException(
                    "Please select a measurement unit.");
        }

        return switch (unit.trim().toLowerCase()) {

            case "grams", "gram", "g" ->
                    new UnitDefinition(
                            "WEIGHT", "Grams", BigDecimal.ONE);

            case "kilograms", "kilogram", "kg" ->
                    new UnitDefinition(
                            "WEIGHT", "Kilograms",
                            new BigDecimal("1000"));

            case "tonnes", "tonne", "metric tonnes", "t" ->
                    new UnitDefinition(
                            "WEIGHT", "Tonnes",
                            new BigDecimal("1000000"));

            case "millilitres", "millilitre", "ml" ->
                    new UnitDefinition(
                            "VOLUME", "Millilitres", BigDecimal.ONE);

            case "litres", "litre", "l" ->
                    new UnitDefinition(
                            "VOLUME", "Litres",
                            new BigDecimal("1000"));

            case "pieces", "piece" ->
                    new UnitDefinition(
                            "COUNT", "Pieces", BigDecimal.ONE);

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
