
package sarurasoko.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import sarurasoko.entity.Notification;
import sarurasoko.entity.User;
import sarurasoko.repository.UserRepository;
import sarurasoko.service.NotificationService;

import java.util.List;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationController(
            NotificationService notificationService,
            UserRepository userRepository) {

        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    // =========================================================
    // VIEW THE LOGGED-IN USER'S NOTIFICATIONS
    // =========================================================

    @GetMapping
    public String showNotifications(
            Authentication authentication,
            Model model) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Authenticated user account was not found."));

        List<Notification> notifications =
                notificationService.getUserNotifications(email);

        long unreadCount =
                notificationService.getUnreadCount(email);

        model.addAttribute("notifications", notifications);
        model.addAttribute("unreadCount", unreadCount);

        // Used by the notification page to display
        // the correct navigation for the logged-in user.
        model.addAttribute("userRole", user.getRole().name());

        return "notifications/list";
    }

    // =========================================================
    // MARK ONE NOTIFICATION AS READ
    // =========================================================

    @PostMapping("/{id}/read")
    public String markAsRead(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            notificationService.markAsRead(
                    id,
                    authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Notification marked as read.");

        } catch (RuntimeException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Unable to update this notification.");

        }

        return "redirect:/notifications";
    }

    // =========================================================
    // MARK ALL NOTIFICATIONS AS READ
    // =========================================================

    @PostMapping("/read-all")
    public String markAllAsRead(
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        notificationService.markAllAsRead(
                authentication.getName());

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "All notifications have been marked as read.");

        return "redirect:/notifications";
    }
}
