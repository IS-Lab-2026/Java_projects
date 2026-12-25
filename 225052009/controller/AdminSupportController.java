
package sarurasoko.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import sarurasoko.entity.SupportRequest;
import sarurasoko.service.SupportRequestService;

@Controller
@RequestMapping("/admin/support")
public class AdminSupportController {

    private final SupportRequestService supportRequestService;

    public AdminSupportController(
            SupportRequestService supportRequestService) {
        this.supportRequestService = supportRequestService;
    }

    // =========================================================
    // ADMIN SUPPORT INBOX
    // =========================================================

@GetMapping
public String supportInbox(
        @RequestParam(value = "status", required = false) String status,
        Model model) {

    List<SupportRequest> allRequests =
            supportRequestService.getAllRequests();

    long openCount = allRequests.stream()
            .filter(request -> "OPEN".equals(request.getStatus()))
            .count();

    long inProgressCount = allRequests.stream()
            .filter(request -> "IN_PROGRESS".equals(request.getStatus()))
            .count();

    long resolvedCount = allRequests.stream()
            .filter(request -> "RESOLVED".equals(request.getStatus()))
            .count();

    String selectedStatus = status;

    if (selectedStatus != null
            && !selectedStatus.equals("OPEN")
            && !selectedStatus.equals("IN_PROGRESS")
            && !selectedStatus.equals("RESOLVED")) {
        selectedStatus = null;
    }

    final String filterStatus = selectedStatus;

    List<SupportRequest> displayedRequests = allRequests;

    if (filterStatus != null) {
        displayedRequests = allRequests.stream()
                .filter(request -> filterStatus.equals(request.getStatus()))
                .toList();
    }

    model.addAttribute("supportRequests", displayedRequests);
    model.addAttribute("selectedStatus", filterStatus);
    model.addAttribute("totalRequests", allRequests.size());
    model.addAttribute("openCount", openCount);
    model.addAttribute("inProgressCount", inProgressCount);
    model.addAttribute("resolvedCount", resolvedCount);

    return "admin/support";
}


    // =========================================================
    // OPEN A SUPPORT CONVERSATION
    // =========================================================

    @GetMapping("/{id}")
    public String viewConversation(
            @PathVariable("id") Long requestId,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            SupportRequest request =
                    supportRequestService.getConversation(
                            requestId, authentication.getName());

            model.addAttribute("supportRequest", request);

            model.addAttribute(
                    "messages",
                    supportRequestService.getConversationMessages(
                            requestId, authentication.getName()));

            return "admin/support-conversation";

        } catch (SecurityException | IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());

            return "redirect:/admin/support";
        }
    }

    // =========================================================
    // REPLY TO A CUSTOMER
    // =========================================================

    @PostMapping("/{id}/reply")
    public String replyToCustomer(
            @PathVariable("id") Long requestId,
            Authentication authentication,
            @RequestParam("message") String message,
            RedirectAttributes redirectAttributes) {

        try {
            supportRequestService.sendReply(
                    requestId,
                    authentication.getName(),
                    message);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your reply has been sent successfully.");

        } catch (SecurityException | IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());
        }

        return "redirect:/admin/support/" + requestId;
    }

    // =========================================================
    // UPDATE SUPPORT REQUEST STATUS
    // =========================================================

    @PostMapping("/{id}/status")
    public String updateStatus(
            @PathVariable("id") Long requestId,
            Authentication authentication,
            @RequestParam("status") String status,
            RedirectAttributes redirectAttributes) {

        try {
            supportRequestService.updateStatus(
                    requestId,
                    authentication.getName(),
                    status);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Support request status updated successfully.");

        } catch (SecurityException | IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());
        }

        return "redirect:/admin/support/" + requestId;
    }

    // =========================================================
    // ASSIGN CONVERSATION TO THE SIGNED-IN ADMINISTRATOR
    // =========================================================

    @PostMapping("/{id}/assign")
    public String assignToMe(
            @PathVariable("id") Long requestId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            supportRequestService.assignToAdministrator(
                    requestId,
                    authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "This support request has been assigned to you.");

        } catch (SecurityException | IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());
        }

        return "redirect:/admin/support/" + requestId;
    }
}
