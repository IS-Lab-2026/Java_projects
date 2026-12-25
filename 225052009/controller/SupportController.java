
package sarurasoko.controller;

import sarurasoko.entity.SupportRequest;
import sarurasoko.service.SupportRequestService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SupportController {

    private final SupportRequestService supportRequestService;

    public SupportController(
            SupportRequestService supportRequestService) {
        this.supportRequestService = supportRequestService;
    }

    @GetMapping("/support")
    public String supportPage(
            Authentication authentication,
            Model model) {

        model.addAttribute("supportRequest", new SupportRequest());

        model.addAttribute("supportRequests",
                supportRequestService.getUserRequests(
                        authentication.getName()));

        return "support/support";
    }

    @PostMapping("/support")
    public String submitSupportRequest(
            @RequestParam String subject,
            @RequestParam String message,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (subject.isBlank() || message.isBlank()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please enter both a subject and a description.");
            return "redirect:/support";
        }

        if (subject.length() > 255 || message.length() > 3000) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Your subject or message is too long.");
            return "redirect:/support";
        }

        supportRequestService.submitRequest(
                authentication.getName(),
                subject.trim(),
                message.trim());

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Your support request has been submitted successfully.");

        return "redirect:/support";
    }

    // Open an individual support conversation.
    @GetMapping("/support/{id}")
    public String viewConversation(
            @PathVariable Long id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            String email = authentication.getName();

            SupportRequest request =
                    supportRequestService.getConversation(id, email);

            model.addAttribute("supportRequest", request);

            model.addAttribute("messages",
                    supportRequestService.getConversationMessages(
                            id, email));

            return "support/conversation";

        } catch (SecurityException | IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This support conversation could not be accessed.");

            return "redirect:/support";
        }
    }

    // Submit a reply to an existing support conversation.
    @PostMapping("/support/{id}/reply")
    public String sendReply(
            @PathVariable Long id,
            @RequestParam String message,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (message == null || message.isBlank()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please enter a message before sending.");
            return "redirect:/support/" + id;
        }

        if (message.trim().length() > 3000) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Your message cannot exceed 3000 characters.");
            return "redirect:/support/" + id;
        }

        try {
            supportRequestService.sendReply(
                    id,
                    authentication.getName(),
                    message.trim());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your reply has been sent successfully.");

        } catch (SecurityException | IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Your reply could not be sent. Please check your access and try again.");
        }

        return "redirect:/support/" + id;
    }
}
