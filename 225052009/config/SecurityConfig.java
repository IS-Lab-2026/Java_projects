package sarurasoko.config;


import java.util.Optional;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;


import sarurasoko.entity.User;
import sarurasoko.repository.UserRepository;
import sarurasoko.service.CustomUserDetailsService;
import org.springframework.security.web.access.intercept.AuthorizationFilter;



@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final UserRepository userRepository;

    public SecurityConfig(
            CustomUserDetailsService customUserDetailsService,
            UserRepository userRepository) {

        this.customUserDetailsService = customUserDetailsService;
        this.userRepository = userRepository;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

      http
    .userDetailsService(customUserDetailsService)

    // Recheck account status and refresh permissions on authenticated requests.
    .addFilterBefore(
        new AccountSecurityFilter(customUserDetailsService),
        AuthorizationFilter.class
    )

    .authorizeHttpRequests(authorize -> authorize

                // Public pages and resources
                .requestMatchers(
                    "/",
                    "/css/**",
                    "/images/**",
                    "/register",
                    "/login",
                    "/forgot-password",
                    "/reset-password"
                ).permitAll()

                // Super Admin control center: Super Admin only
                .requestMatchers("/admin/owner/**")
                    .hasRole("SUPER_ADMIN")

                // Support management: assigned permission or Super Admin
                .requestMatchers(
                    "/admin/support",
                    "/admin/support/**"
                ).hasAnyAuthority(
                    "SUPPORT_MANAGEMENT",
                    "ROLE_SUPER_ADMIN"
                )

                // Announcement management: assigned permission or Super Admin
                .requestMatchers(
                    "/admin/announcements",
                    "/admin/announcements/**"
                ).hasAnyAuthority(
                    "ANNOUNCEMENT_MANAGEMENT",
                    "ROLE_SUPER_ADMIN"
                )

                // The admin dashboard is available to both admin roles.
                // Its displayed information will be filtered separately.
                .requestMatchers("/admin/dashboard")
                    .hasAnyRole("ADMIN", "SUPER_ADMIN")

                // Deny every other admin URL unless explicitly authorized above.
                .requestMatchers("/admin/**").denyAll()

                // Preserve farmer access
                .requestMatchers("/farmer/**").hasRole("FARMER")

                // Preserve buyer access
                .requestMatchers("/buyer/**").hasRole("BUYER")

                // Other pages require authentication
                .anyRequest().authenticated()
            )

            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler((request, response, authentication) -> {

                    Optional<User> userOptional =
                        userRepository.findByEmail(authentication.getName());

                    if (userOptional.isPresent()
                            && !userOptional.get().isEnabled()) {

                        SecurityContextHolder.clearContext();

                        if (request.getSession(false) != null) {
                            request.getSession(false).invalidate();
                        }

                        response.sendRedirect("/login?suspended");
                        return;
                    }

                    response.sendRedirect("/dashboard");
                })
                .permitAll()
            )

            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        return http.build();
    }
}