
package sarurasoko.controller;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Set;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import sarurasoko.entity.AdminPermission;
import sarurasoko.entity.Announcement.Audience;
import sarurasoko.entity.User;
import sarurasoko.repository.UserRepository;
import sarurasoko.service.AnnouncementService;
import sarurasoko.service.SupportRequestService;
import sarurasoko.service.UserService;

@Controller
public class AdminController {

    private final SupportRequestService supportRequestService;
    private final UserRepository userRepository;
    private final UserService userService;
    private final AnnouncementService announcementService;

    public AdminController(
            SupportRequestService supportRequestService,
            UserRepository userRepository,
            UserService userService,
            AnnouncementService announcementService) {

        this.supportRequestService = supportRequestService;
        this.userRepository = userRepository;
        this.userService = userService;
        this.announcementService = announcementService;
    }

    // PERMISSION CHECK
    private boolean hasPermission(
            Authentication authentication,
            String permission) {

        return authentication != null
                && authentication.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority().equals(permission)
                                || authority.getAuthority()
                                        .equals("ROLE_SUPER_ADMIN"));
    }

    // ADMIN DASHBOARD
    @GetMapping("/admin/dashboard")
    public String adminDashboard(
            Authentication authentication,
            Model model) {

        boolean canViewOverview =
                hasPermission(authentication, "PLATFORM_OVERVIEW");

        boolean canManageSupport =
                hasPermission(authentication, "SUPPORT_MANAGEMENT");

        boolean canManageAnnouncements =
                hasPermission(authentication, "ANNOUNCEMENT_MANAGEMENT");

        boolean canManageUsers =
                hasPermission(authentication, "USER_MANAGEMENT");

        boolean canManageAdmins =
                hasPermission(authentication, "ADMIN_MANAGEMENT");

        if (canManageSupport) {

            var requests = supportRequestService.getAllRequests();

            model.addAttribute("supportRequests", requests);
            model.addAttribute("totalRequests", requests.size());
            model.addAttribute(
                    "openRequests",
                    requests.stream()
                            .filter(request ->
                                    "OPEN".equals(request.getStatus()))
                            .count());

        } else {

            model.addAttribute(
                    "supportRequests",
                    Collections.emptyList());
            model.addAttribute("totalRequests", 0);
            model.addAttribute("openRequests", 0);
        }

        if (canViewOverview) {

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

        } else {

            model.addAttribute("totalUsers", 0);
            model.addAttribute("totalFarmers", 0);
            model.addAttribute("totalBuyers", 0);
            model.addAttribute("totalAdmins", 0);
            model.addAttribute("totalSuperAdmins", 0);
        }

        model.addAttribute("canViewOverview", canViewOverview);
        model.addAttribute("canManageSupport", canManageSupport);
        model.addAttribute(
                "canManageAnnouncements",
                canManageAnnouncements);
        model.addAttribute("canManageUsers", canManageUsers);
        model.addAttribute("canManageAdmins", canManageAdmins);

        return "admin/dashboard";
    }

    // ANNOUNCEMENT MANAGEMENT
    @GetMapping("/admin/announcements")
    public String manageAnnouncements(
            Authentication authentication,
            Model model) {

        model.addAttribute(
                "announcements",
                announcementService.getAllAnnouncements(
                        authentication.getName()));

        model.addAttribute("audiences", Audience.values());

        return "admin/announcements";
    }

    @PostMapping("/admin/announcements/create")
    public String createAnnouncement(
            Authentication authentication,
            @RequestParam("title") String title,
            @RequestParam("message") String message,
            @RequestParam("audience") Audience audience,
            @RequestParam("publishAt")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime publishAt,
            @RequestParam(value = "expiresAt", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime expiresAt,
            RedirectAttributes redirectAttributes) {

        try {

            announcementService.createAnnouncement(
                    authentication.getName(),
                    title,
                    message,
                    audience,
                    null,
                    publishAt,
                    expiresAt);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Announcement created successfully.");

        } catch (IllegalArgumentException | SecurityException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());
        }

        return "redirect:/admin/announcements";
    }

    @PostMapping("/admin/announcements/{id}/status")
    public String updateAnnouncementStatus(
            Authentication authentication,
            @PathVariable("id") Long announcementId,
            @RequestParam("active") boolean active,
            RedirectAttributes redirectAttributes) {

        try {

            announcementService.updateAnnouncementStatus(
                    authentication.getName(),
                    announcementId,
                    active);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Announcement status updated successfully.");

        } catch (IllegalArgumentException | SecurityException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());
        }

        return "redirect:/admin/announcements";
    }

    // SUPER ADMIN: USER MANAGEMENT
    @GetMapping("/admin/owner/users")
    public String manageUsers(Model model) {

        model.addAttribute("users", userService.getAllUsers());

        return "admin/owner/users";
    }

    @PostMapping("/admin/owner/users/{id}/status")
    public String updateUserStatus(
            @PathVariable("id") Long userId,
            @RequestParam("enabled") boolean enabled,
            RedirectAttributes redirectAttributes) {

        try {

            userService.updateAccountStatus(userId, enabled);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "User account status updated.");

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());
        }

        return "redirect:/admin/owner/users";
    }

    // SUPER ADMIN: ADMINISTRATOR MANAGEMENT
    @GetMapping("/admin/owner/admins")
    public String manageAdministrators(Model model) {

        model.addAttribute(
                "administrators",
                userService.getAllAdministrators());

        model.addAttribute(
                "assignablePermissions",
                userService.getAssignableAdminPermissions());

        return "admin/owner/admins";
    }

    // CREATE ADMINISTRATOR
    @PostMapping("/admin/owner/admins/create")
    public String createAdministrator(
            @RequestParam("fullName") String fullName,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("location") String location,
            @RequestParam("temporaryPassword") String temporaryPassword,
            @RequestParam(value = "permissions", required = false)
            Set<AdminPermission> permissions,
            RedirectAttributes redirectAttributes) {

        try {

            userService.createAdministrator(
                    fullName,
                    email,
                    phone,
                    location,
                    temporaryPassword,
                    permissions);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Administrator account created successfully.");

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());
        }

        return "redirect:/admin/owner/admins";
    }

    // UPDATE ADMINISTRATOR PERMISSIONS
    @PostMapping("/admin/owner/admins/{id}/permissions")
    public String updateAdministratorPermissions(
            @PathVariable("id") Long administratorId,
            @RequestParam(value = "permissions", required = false)
            Set<AdminPermission> permissions,
            RedirectAttributes redirectAttributes) {

        try {

            userService.updateAdministratorPermissions(
                    administratorId,
                    permissions);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Administrator permissions updated successfully.");

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());
        }

        return "redirect:/admin/owner/admins";
    }

    // ACTIVATE OR SUSPEND ADMINISTRATOR
    @PostMapping("/admin/owner/admins/{id}/status")
    public String updateAdministratorStatus(
            @PathVariable("id") Long administratorId,
            @RequestParam("enabled") boolean enabled,
            RedirectAttributes redirectAttributes) {

        try {

            userService.updateAdministratorStatus(
                    administratorId,
                    enabled);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    enabled
                            ? "Administrator account activated."
                            : "Administrator account suspended.");

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());
        }

        return "redirect:/admin/owner/admins";
    }

 // SUPER ADMIN: REMOVE ADMINISTRATOR ACCESS SAFELY
@PostMapping("/admin/owner/admins/{id}/remove-access")
public String removeAdministratorAccess(
        @PathVariable("id") Long administratorId,
        RedirectAttributes redirectAttributes) {

    try {

        userService.removeAdministratorAccess(administratorId);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Administrator access removed. The account and its historical records have been preserved."
        );

    } catch (IllegalArgumentException exception) {

        redirectAttributes.addFlashAttribute(
                "errorMessage",
                exception.getMessage()
        );
    }

    return "redirect:/admin/owner/admins";
}
}
