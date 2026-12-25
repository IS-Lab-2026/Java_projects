
package sarurasoko.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import sarurasoko.entity.BuyerDemand;
import sarurasoko.entity.FarmerSupplyResponse;
import sarurasoko.entity.FarmerSupplyResponse.ResponseStatus;
import sarurasoko.entity.Produce;

import sarurasoko.repository.BuyerDemandRepository;
import sarurasoko.repository.FarmerSupplyResponseRepository;
import sarurasoko.repository.ProduceRepository;

import sarurasoko.service.BuyerDemandService;
import sarurasoko.service.FarmerSupplyResponseService;

@Controller
public class BuyerDemandController {

    private final BuyerDemandService buyerDemandService;
    private final BuyerDemandRepository buyerDemandRepository;
    private final ProduceRepository produceRepository;
    private final FarmerSupplyResponseRepository responseRepository;
    private final FarmerSupplyResponseService responseService;

    public BuyerDemandController(
            BuyerDemandService buyerDemandService,
            BuyerDemandRepository buyerDemandRepository,
            ProduceRepository produceRepository,
            FarmerSupplyResponseRepository responseRepository,
            FarmerSupplyResponseService responseService) {

        this.buyerDemandService = buyerDemandService;
        this.buyerDemandRepository = buyerDemandRepository;
        this.produceRepository = produceRepository;
        this.responseRepository = responseRepository;
        this.responseService = responseService;
    }

    // =========================================================
    // BUYER: SHOW CREATE DEMAND FORM
    // =========================================================

    @GetMapping("/buyer/demands/new")
    public String showCreateDemandForm(Model model) {

        model.addAttribute("demand", new BuyerDemand());

        return "buyer/create-demand";
    }

    // =========================================================
    // BUYER: PUBLISH A NEW DEMAND
    // =========================================================

    @PostMapping("/buyer/demands")
    public String createDemand(
            @ModelAttribute("demand") BuyerDemand demand,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            buyerDemandService.createDemand(
                    demand,
                    authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your demand has been published successfully!");

            return "redirect:/buyer/my-demands";

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());

            return "redirect:/buyer/demands/new";
        }
    }

    // =========================================================
    // BUYER: VIEW DEMANDS AND COMBINED FARMER SUPPLY RESPONSES
    // =========================================================

    @GetMapping("/buyer/my-demands")
    public String showMyDemands(
            Authentication authentication,
            Model model) {

        List<BuyerDemand> demands =
                buyerDemandRepository
                        .findByBuyer_EmailOrderByCreatedAtDesc(
                                authentication.getName());

        Map<Long, List<FarmerSupplyResponse>> responsesByDemand =
                new HashMap<>();

        Map<Long, BigDecimal> acceptedQuantityByDemand =
                new HashMap<>();

        Map<Long, BigDecimal> remainingQuantityByDemand =
                new HashMap<>();

        Map<Long, BigDecimal> coveragePercentageByDemand =
                new HashMap<>();

        for (BuyerDemand demand : demands) {

            // Load all farmer responses for this demand.
            List<FarmerSupplyResponse> responses =
                    responseRepository.findByDemand_IdOrderByCreatedAtDesc(
                            demand.getId());

            responsesByDemand.put(demand.getId(), responses);

            // Calculate the total quantity of accepted offers.
            BigDecimal acceptedNormalized =
                    responseRepository.getTotalAcceptedQuantity(
                            demand.getId(),
                            ResponseStatus.ACCEPTED);

            if (acceptedNormalized == null) {
                acceptedNormalized = BigDecimal.ZERO;
            }

            BigDecimal demandNormalized =
                    demand.getNormalizedQuantity();

            BigDecimal requestedQuantity =
                    demand.getQuantity();

            // Avoid division errors if invalid legacy data exists.
            if (demandNormalized == null ||
                    requestedQuantity == null ||
                    demandNormalized.compareTo(BigDecimal.ZERO) <= 0 ||
                    requestedQuantity.compareTo(BigDecimal.ZERO) <= 0) {

                acceptedQuantityByDemand.put(
                        demand.getId(), BigDecimal.ZERO);

                remainingQuantityByDemand.put(
                        demand.getId(), BigDecimal.ZERO);

                coveragePercentageByDemand.put(
                        demand.getId(), BigDecimal.ZERO);

                continue;
            }

            // Convert the normalized base quantity into
            // the buyer's original requested measurement unit.
            BigDecimal conversionFactor =
                    demandNormalized.divide(
                            requestedQuantity,
                            12,
                            RoundingMode.HALF_UP);

            // Calculate accepted quantity in the buyer's unit.
            BigDecimal acceptedQuantity =
                    acceptedNormalized.divide(
                            conversionFactor,
                            8,
                            RoundingMode.HALF_UP);

            // Calculate the remaining requested quantity.
            BigDecimal remainingNormalized =
                    demandNormalized.subtract(acceptedNormalized);

            if (remainingNormalized.compareTo(BigDecimal.ZERO) < 0) {
                remainingNormalized = BigDecimal.ZERO;
            }

            BigDecimal remainingQuantity =
                    remainingNormalized.divide(
                            conversionFactor,
                            8,
                            RoundingMode.HALF_UP);

            // Calculate how much of the demand is covered.
            BigDecimal coveragePercentage =
                    acceptedNormalized
                            .multiply(new BigDecimal("100"))
                            .divide(
                                    demandNormalized,
                                    1,
                                    RoundingMode.HALF_UP);

            if (coveragePercentage.compareTo(new BigDecimal("100")) > 0) {
                coveragePercentage = new BigDecimal("100.0");
            }

            // Store the calculated values for the Thymeleaf page.
            acceptedQuantityByDemand.put(
                    demand.getId(), acceptedQuantity);

            remainingQuantityByDemand.put(
                    demand.getId(), remainingQuantity);

            coveragePercentageByDemand.put(
                    demand.getId(), coveragePercentage);
        }

        model.addAttribute("demands", demands);

        model.addAttribute(
                "responsesByDemand",
                responsesByDemand);

        model.addAttribute(
                "acceptedQuantityByDemand",
                acceptedQuantityByDemand);

        model.addAttribute(
                "remainingQuantityByDemand",
                remainingQuantityByDemand);

        model.addAttribute(
                "coveragePercentageByDemand",
                coveragePercentageByDemand);

        return "buyer/my-demands";
    }

    // =========================================================
    // BUYER: SHOW EDIT DEMAND FORM
    // =========================================================

    @GetMapping("/buyer/demands/{id}/edit")
    public String showEditDemandForm(
            @PathVariable Long id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        BuyerDemand demand =
                buyerDemandRepository.findById(id).orElse(null);

        if (demand == null ||
                !demand.getBuyer().getEmail()
                        .equals(authentication.getName())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Demand not found or access denied.");

            return "redirect:/buyer/my-demands";
        }

        if (demand.getStatus() != BuyerDemand.DemandStatus.OPEN) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Only open demands can be edited.");

            return "redirect:/buyer/my-demands";
        }

        model.addAttribute("demand", demand);

        return "buyer/edit-demand";
    }

    // =========================================================
    // BUYER: UPDATE EXISTING DEMAND
    // =========================================================

    @PostMapping("/buyer/demands/{id}/update")
    public String updateDemand(
            @PathVariable Long id,
            @ModelAttribute("demand") BuyerDemand updatedDemand,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            buyerDemandService.updateDemand(
                    id,
                    updatedDemand,
                    authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your demand has been updated successfully!");

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());
        }

        return "redirect:/buyer/my-demands";
    }

    // =========================================================
    // BUYER: CLOSE DEMAND
    // =========================================================

    @PostMapping("/buyer/demands/{id}/close")
    public String closeDemand(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            buyerDemandService.closeDemand(
                    id,
                    authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your demand has been closed successfully!");

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());
        }

        return "redirect:/buyer/my-demands";
    }

    // =========================================================
    // BUYER: ACCEPT FARMER SUPPLY RESPONSE
    // =========================================================

    @PostMapping("/buyer/supply-responses/{responseId}/accept")
    public String acceptSupplyResponse(
            @PathVariable Long responseId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            responseService.acceptResponse(
                    responseId,
                    authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Farmer supply response accepted successfully!");

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());
        }

        return "redirect:/buyer/my-demands";
    }

    // =========================================================
    // BUYER: REJECT FARMER SUPPLY RESPONSE
    // =========================================================

    @PostMapping("/buyer/supply-responses/{responseId}/reject")
    public String rejectSupplyResponse(
            @PathVariable Long responseId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            responseService.rejectResponse(
                    responseId,
                    authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Farmer supply response rejected.");

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());
        }

        return "redirect:/buyer/my-demands";
    }

    // =========================================================
    // FARMER: BROWSE OPEN BUYER DEMANDS
    // =========================================================

    @GetMapping("/farmer/buyer-demands")
    public String browseBuyerDemands(
            Authentication authentication,
            Model model) {

        List<BuyerDemand> demands =
                buyerDemandRepository
                        .findByStatusOrderByCreatedAtDesc(
                                BuyerDemand.DemandStatus.OPEN);

        List<Produce> myProduces =
                produceRepository.findByFarmer_Email(
                        authentication.getName());

        model.addAttribute("demands", demands);
        model.addAttribute("myProduces", myProduces);

        return "farmer/buyer-demands";
    }
}
