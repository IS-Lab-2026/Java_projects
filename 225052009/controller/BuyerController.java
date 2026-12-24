
package sarurasoko.controller;

import sarurasoko.entity.Produce;
import sarurasoko.entity.PurchaseRequest;
import sarurasoko.entity.FutureHarvestBooking;

import sarurasoko.repository.ProduceRepository;
import sarurasoko.repository.PurchaseRequestRepository;
import sarurasoko.repository.FutureHarvestBookingRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class BuyerController {

    private final ProduceRepository produceRepository;
    private final PurchaseRequestRepository purchaseRequestRepository;
    private final FutureHarvestBookingRepository futureHarvestBookingRepository;

    private static final List<PurchaseRequest.RequestStatus> COMMITTED_ORDER_STATUSES =
            List.of(
                    PurchaseRequest.RequestStatus.ACCEPTED,
                    PurchaseRequest.RequestStatus.DISPATCHED,
                    PurchaseRequest.RequestStatus.COMPLETED
            );

    public BuyerController(
            ProduceRepository produceRepository,
            PurchaseRequestRepository purchaseRequestRepository,
            FutureHarvestBookingRepository futureHarvestBookingRepository) {

        this.produceRepository = produceRepository;
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.futureHarvestBookingRepository = futureHarvestBookingRepository;
    }

    @GetMapping("/buyer/marketplace")
    public String showMarketplace(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            Model model) {

        List<Produce> produceList;

        if (keyword != null && !keyword.isBlank()) {

            produceList = produceRepository
                    .findByProductNameContainingIgnoreCaseOrderByCreatedAtDesc(
                            keyword.trim());

        } else if (category != null && !category.isBlank()) {

            produceList = produceRepository
                    .findByCategoryIgnoreCaseOrderByCreatedAtDesc(
                            category.trim());

        } else {

            produceList =
                    produceRepository.findAllByOrderByCreatedAtDesc();
        }

        Map<Long, BigDecimal> availableQuantities = new HashMap<>();

        for (Produce produce : produceList) {

            if (produce.getListingType()
                    == Produce.ListingType.EXPECTED_HARVEST) {

                availableQuantities.put(
                        produce.getId(),
                        BigDecimal.ZERO);

                continue;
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

            BigDecimal availableQuantity =
                    produce.getQuantity()
                            .subtract(committedOrderQuantity)
                            .subtract(committedBookingQuantity);

            if (availableQuantity.compareTo(BigDecimal.ZERO) < 0) {
                availableQuantity = BigDecimal.ZERO;
            }

            availableQuantities.put(
                    produce.getId(),
                    availableQuantity);
        }

        model.addAttribute("produceList", produceList);
        model.addAttribute("availableQuantities", availableQuantities);
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);

        return "buyer/marketplace";
    }

    @GetMapping("/buyer/product/{id}")
    public String showProductDetails(
            @PathVariable Long id,
            Model model) {

        Produce produce = produceRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found."));

        BigDecimal availableQuantity;

        if (produce.getListingType()
                == Produce.ListingType.EXPECTED_HARVEST) {

            availableQuantity = BigDecimal.ZERO;

        } else {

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

            availableQuantity =
                    produce.getQuantity()
                            .subtract(committedOrderQuantity)
                            .subtract(committedBookingQuantity);

            if (availableQuantity.compareTo(BigDecimal.ZERO) < 0) {
                availableQuantity = BigDecimal.ZERO;
            }
        }

        model.addAttribute("produce", produce);
        model.addAttribute("availableQuantity", availableQuantity);

        return "buyer/product-details";
    }
}
