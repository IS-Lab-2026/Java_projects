
package sarurasoko.controller;

import sarurasoko.entity.FarmerSupplyResponse;
import sarurasoko.service.FarmerSupplyResponseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class FarmerSupplyResponseController {

    private final FarmerSupplyResponseService responseService;

    public FarmerSupplyResponseController(
            FarmerSupplyResponseService responseService) {
        this.responseService = responseService;
    }
// FARMER: View all supply responses submitted by the logged-in farmer.
@GetMapping("/farmer/my-supply-responses")
public String mySupplyResponses(
        Authentication authentication,
        Model model) {

    List<FarmerSupplyResponse> responses =
            responseService.getFarmerResponses(authentication.getName());

    model.addAttribute("responses", responses);

    return "farmer/my-supply-responses";
}
    // FARMER: Respond directly to a buyer's open demand.
    @PostMapping("/farmer/demands/{demandId}/respond")
    public String submitResponse(
            @PathVariable Long demandId,
            @RequestParam String productName,
            @RequestParam BigDecimal offeredQuantity,
            @RequestParam String unit,
            @RequestParam BigDecimal unitPrice,
            @RequestParam String priceUnit,
            @RequestParam LocalDate availabilityDate,
            @RequestParam(required = false) String message,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            responseService.submitResponse(
                    demandId,
                    productName,
                    offeredQuantity,
                    unit,
                    unitPrice,
                    priceUnit,
                    availabilityDate,
                    message,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your supply response has been submitted successfully!"
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/farmer/buyer-demands";
    }

    // FARMER: Withdraw a pending supply response.
    @PostMapping("/farmer/supply-responses/{responseId}/withdraw")
    public String withdrawResponse(
            @PathVariable Long responseId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            responseService.withdrawResponse(
                    responseId,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your supply response has been withdrawn."
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/farmer/buyer-demands";
    }
}
