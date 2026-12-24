
package sarurasoko.controller;

import sarurasoko.entity.User;
import sarurasoko.repository.UserRepository;
import sarurasoko.service.NotificationService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SuperAdminController {

    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public SuperAdminController(
            UserRepository userRepository,
            NotificationService notificationService) {

        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    // =========================================================
    // SUPER ADMIN CONTROL CENTER
    // =========================================================

    @GetMapping("/admin/owner/dashboard")
    public String superAdminDashboard(
            Authentication authentication,
            Model model) {

        User owner = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Super Admin account not found."));

        String fullName = owner.getFullName() == null
                ? "Super Admin"
                : owner.getFullName().trim();

        String firstName = fullName.isEmpty()
                ? "Super Admin"
                : fullName.split("\\s+")[0];

        model.addAttribute("firstName", firstName);
        model.addAttribute("fullName", fullName);

        // Platform statistics
        model.addAttribute("totalUsers", userRepository.count());

        model.addAttribute(
                "totalFarmers",
                userRepository.countByRole(User.Role.FARMER));

        model.addAttribute(
                "totalBuyers",
                userRepository.countByRole(User.Role.BUYER));

        model.addAttribute(
                "totalAdmins",
                userRepository.countByRole(User.Role.ADMIN));

        model.addAttribute(
                "totalSuperAdmins",
                userRepository.countByRole(User.Role.SUPER_ADMIN));

        // Notification summary
        model.addAttribute(
                "unreadCount",
                notificationService.getUnreadCount(
                        authentication.getName()));

        return "admin/owner/dashboard";
    }
}
