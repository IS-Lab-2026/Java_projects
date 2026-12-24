
package sarurasoko.controller;

import sarurasoko.entity.User;
import sarurasoko.entity.Announcement.Audience;
import sarurasoko.repository.UserRepository;
import sarurasoko.service.NotificationService;
import sarurasoko.service.AnnouncementService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class DashboardController {

    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AnnouncementService announcementService;

    public DashboardController(
            UserRepository userRepository,
            NotificationService notificationService,
            AnnouncementService announcementService) {

        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.announcementService = announcementService;
    }

    // ROLE-BASED DASHBOARD REDIRECTION
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_SUPER_ADMIN"))) {
            return "redirect:/admin/dashboard";
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_FARMER"))) {
            return "redirect:/farmer/dashboard";
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_BUYER"))) {
            return "redirect:/buyer/dashboard";
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"))) {
            return "redirect:/admin/dashboard";
        }

        return "redirect:/login?error";
    }

    // FARMER DASHBOARD
    @GetMapping("/farmer/dashboard")
    public String farmerDashboard(
            Authentication authentication,
            Model model) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalStateException("User account not found."));

        String fullName = user.getFullName() == null
                ? ""
                : user.getFullName().trim();

        String firstName = fullName.isEmpty()
                ? "Farmer"
                : fullName.split("\\s+")[0];

        long unreadCount = notificationService.getUnreadCount(email);

        model.addAttribute("firstName", firstName);
        model.addAttribute("unreadCount", unreadCount);
        model.addAttribute(
                "announcements",
                announcementService.getUnreadAnnouncements(
                        email, Audience.FARMERS));

        return "farmer/dashboard";
    }

    // BUYER DASHBOARD
    @GetMapping("/buyer/dashboard")
    public String buyerDashboard(
            Authentication authentication,
            Model model) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalStateException("User account not found."));

        String fullName = user.getFullName() == null
                ? ""
                : user.getFullName().trim();

        String firstName = fullName.isEmpty()
                ? "Buyer"
                : fullName.split("\\s+")[0];

        long unreadCount = notificationService.getUnreadCount(email);

        model.addAttribute("firstName", firstName);
        model.addAttribute("unreadCount", unreadCount);
        model.addAttribute(
                "announcements",
                announcementService.getUnreadAnnouncements(
                        email, Audience.BUYERS));

        return "buyer/dashboard";
    }

    // MARK ANNOUNCEMENT AS READ
    @PostMapping("/announcements/{id}/read")
    public String markAnnouncementAsRead(
            @PathVariable Long id,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("User account not found."));

        if (user.getRole() == User.Role.FARMER) {

            announcementService.markAnnouncementAsRead(
                    authentication.getName(),
                    id,
                    Audience.FARMERS);

            return "redirect:/farmer/dashboard";
        }

        if (user.getRole() == User.Role.BUYER) {

            announcementService.markAnnouncementAsRead(
                    authentication.getName(),
                    id,
                    Audience.BUYERS);

            return "redirect:/buyer/dashboard";
        }

        return "redirect:/dashboard";
    }
}
