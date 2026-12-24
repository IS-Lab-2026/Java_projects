
package sarurasoko.controller;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;
import sarurasoko.entity.User;
import sarurasoko.service.PasswordResetService;
import sarurasoko.service.ResendEmailService;
import sarurasoko.service.UserService;

@Controller
public class AuthController {

    private static final Logger logger =
            LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;
    private final PasswordResetService passwordResetService;
    private final ResendEmailService resendEmailService;
    private final String applicationBaseUrl;

    public AuthController(
            UserService userService,
            PasswordResetService passwordResetService,
            ResendEmailService resendEmailService,
            @Value("${sarurasoko.app.base-url:http://localhost:8080}")
            String applicationBaseUrl) {

        this.userService = userService;
        this.passwordResetService = passwordResetService;
        this.resendEmailService = resendEmailService;
        this.applicationBaseUrl = applicationBaseUrl.replaceAll("/+$", "");
    }

    // LOGIN
    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    // REGISTRATION FORM
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {

        model.addAttribute("user", new User());

        return "register";
    }

    // REGISTER FARMER OR BUYER
    @PostMapping("/register")
    public String registerUser(
            @Valid User user,
            BindingResult result,
            @RequestParam("confirmPassword") String confirmPassword,
            Model model) {

        if (result.hasErrors()) {
            return "register";
        }

        if (user.getRole() != User.Role.FARMER
                && user.getRole() != User.Role.BUYER) {

            model.addAttribute("error",
                    "Only Farmer and Buyer accounts can register.");

            return "register";
        }

        if (user.getPassword() == null
                || !user.getPassword().equals(confirmPassword)) {

            model.addAttribute("error",
                    "Your passwords do not match.");

            return "register";
        }

        try {

            userService.registerUser(user);

            return "redirect:/login?registered";

        } catch (IllegalArgumentException exception) {

            model.addAttribute("error", exception.getMessage());

            return "register";
        }
    }

    // DISPLAY FORGOT PASSWORD FORM
    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "forgot-password";
    }

    // PROCESS FORGOT PASSWORD REQUEST
    @PostMapping("/forgot-password")
    public String processForgotPassword(
            @RequestParam("email") String email,
            Model model) {

        try {

            Optional<String> optionalToken =
                    passwordResetService.createPasswordResetToken(email);

            if (optionalToken.isPresent()) {

                String resetLink = applicationBaseUrl
                        + "/reset-password?token="
                        + optionalToken.get();

                resendEmailService.sendPasswordResetEmail(
                        email.trim(),
                        resetLink);
            }

        } catch (RuntimeException exception) {

            logger.error(
                    "Password reset request failed during token creation or email delivery.",
                    exception);
        }

        model.addAttribute(
                "message",
                "If an account exists with that email address, "
                + "password reset instructions will be sent.");

        return "forgot-password";
    }

    // DISPLAY RESET PASSWORD FORM
    @GetMapping("/reset-password")
    public String showResetPasswordForm(
            @RequestParam(name = "token", required = false) String token,
            Model model) {

        if (!passwordResetService.isTokenValid(token)) {
            return "redirect:/forgot-password?invalidLink";
        }

        model.addAttribute("token", token);

        return "reset-password";
    }

    // PROCESS NEW PASSWORD
    @PostMapping("/reset-password")
    public String processResetPassword(
            @RequestParam("token") String token,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            Model model) {

        try {

            passwordResetService.resetPassword(
                    token,
                    newPassword,
                    confirmPassword);

            return "redirect:/login?passwordReset";

        } catch (IllegalArgumentException exception) {

            model.addAttribute("error", exception.getMessage());
            model.addAttribute("token", token);

            return "reset-password";
        }
    }
}
