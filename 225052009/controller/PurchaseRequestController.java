
package sarurasoko.controller;

import sarurasoko.entity.PurchaseRequest;
import sarurasoko.service.PurchaseRequestService;
import sarurasoko.repository.PurchaseRequestRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class PurchaseRequestController {

    private final PurchaseRequestService purchaseRequestService;
    private final PurchaseRequestRepository purchaseRequestRepository;

    public PurchaseRequestController(
            PurchaseRequestService purchaseRequestService,
            PurchaseRequestRepository purchaseRequestRepository) {

        this.purchaseRequestService = purchaseRequestService;
        this.purchaseRequestRepository = purchaseRequestRepository;
    }

    // BUYER: Submit a purchase request.
    @PostMapping("/buyer/product/{id}/request")
    public String submitPurchaseRequest(
            @PathVariable Long id,
            @RequestParam BigDecimal requestedQuantity,
            @RequestParam String buyerUnit,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            purchaseRequestService.createRequest(
                    id,
                    requestedQuantity,
                    buyerUnit,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your purchase request has been submitted successfully!"
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/buyer/product/" + id;
    }

    // BUYER: View purchase requests submitted by the logged-in buyer.
    @GetMapping("/buyer/my-orders")
    public String buyerMyOrders(
            Authentication authentication,
            Model model) {

        List<PurchaseRequest> requests =
                purchaseRequestRepository
                        .findByBuyer_EmailOrderByCreatedAtDesc(
                                authentication.getName());

        model.addAttribute("requests", requests);

        return "buyer/my-orders";
    }

    // BUYER: View details of an individual order.
    @GetMapping("/buyer/my-orders/{id}")
    public String buyerOrderDetails(
            @PathVariable Long id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        PurchaseRequest request =
                purchaseRequestRepository.findWithDetailsById(id)
                        .orElse(null);

        if (request == null ||
                !request.getBuyer().getEmail()
                        .equals(authentication.getName())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Order not found or access denied."
            );

            return "redirect:/buyer/my-orders";
        }

        model.addAttribute("request", request);

        boolean contactUnlocked = isContactUnlocked(request);

        model.addAttribute("contactUnlocked", contactUnlocked);

        if (contactUnlocked) {
            model.addAttribute(
                    "otherPartyName",
                    request.getProduce().getFarmer().getFullName()
            );

            model.addAttribute(
                    "otherPartyPhone",
                    request.getProduce().getFarmer().getPhone()
            );
        }

        return "buyer/order-details";
    }

    // BUYER: Confirm receipt of a dispatched order.
    @PostMapping("/buyer/my-orders/{id}/complete")
    public String completePurchaseRequest(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            purchaseRequestService.completeRequest(
                    id,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Receipt confirmed successfully! Your order is now completed."
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/buyer/my-orders/" + id;
    }

    // FARMER: View purchase requests received.
    @GetMapping("/farmer/purchase-requests")
    public String farmerPurchaseRequests(
            Authentication authentication,
            Model model) {

        List<PurchaseRequest> requests =
                purchaseRequestRepository
                        .findByProduce_Farmer_EmailOrderByCreatedAtDesc(
                                authentication.getName());

        model.addAttribute("requests", requests);

        return "farmer/purchase-requests";
    }

    // FARMER: View details of an order for the logged-in farmer.
    @GetMapping("/farmer/purchase-requests/{id}")
    public String farmerOrderDetails(
            @PathVariable Long id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        PurchaseRequest request =
                purchaseRequestRepository.findWithDetailsById(id)
                        .orElse(null);

        if (request == null ||
                !request.getProduce().getFarmer().getEmail()
                        .equals(authentication.getName())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Order not found or access denied."
            );

            return "redirect:/farmer/purchase-requests";
        }

        model.addAttribute("request", request);

        boolean contactUnlocked = isContactUnlocked(request);

        model.addAttribute("contactUnlocked", contactUnlocked);

        if (contactUnlocked) {
            model.addAttribute(
                    "otherPartyName",
                    request.getBuyer().getFullName()
            );

            model.addAttribute(
                    "otherPartyPhone",
                    request.getBuyer().getPhone()
            );
        }

        return "farmer/order-details";
    }

    // FARMER: Accept a purchase request.
    @PostMapping("/farmer/purchase-requests/{id}/accept")
    public String acceptPurchaseRequest(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            purchaseRequestService.acceptRequest(
                    id,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Purchase request accepted successfully!"
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/farmer/purchase-requests";
    }

    // FARMER: Reject a purchase request.
    @PostMapping("/farmer/purchase-requests/{id}/reject")
    public String rejectPurchaseRequest(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            purchaseRequestService.rejectRequest(
                    id,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Purchase request rejected successfully!"
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/farmer/purchase-requests";
    }

    // FARMER: Dispatch an accepted order.
    @PostMapping("/farmer/purchase-requests/{id}/dispatch")
    public String dispatchPurchaseRequest(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            purchaseRequestService.dispatchRequest(
                    id,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Order marked as dispatched successfully!"
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/farmer/purchase-requests/" + id;
    }

    // Keep contact information private until an order is accepted.
    private boolean isContactUnlocked(PurchaseRequest request) {

        return request.getStatus() == PurchaseRequest.RequestStatus.ACCEPTED
                || request.getStatus() == PurchaseRequest.RequestStatus.DISPATCHED
                || request.getStatus() == PurchaseRequest.RequestStatus.COMPLETED;
    }
}
