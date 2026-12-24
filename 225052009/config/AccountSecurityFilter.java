
package sarurasoko.config;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

import sarurasoko.service.CustomUserDetailsService;

public class AccountSecurityFilter extends OncePerRequestFilter {

    private final CustomUserDetailsService userDetailsService;

    public AccountSecurityFilter(
            CustomUserDetailsService userDetailsService) {

        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getPrincipal() == null
                || "anonymousUser".equals(authentication.getPrincipal())) {

            filterChain.doFilter(request, response);
            return;
        }

        try {

            UserDetails currentUser =
                    userDetailsService.loadUserByUsername(
                            authentication.getName()
                    );

            // Immediately terminate access for disabled accounts.
            if (!currentUser.isEnabled()) {

                SecurityContextHolder.clearContext();

                HttpSession session = request.getSession(false);

                if (session != null) {
                    session.invalidate();
                }

                response.sendRedirect(
                        request.getContextPath() + "/login?account-disabled"
                );

                return;
            }

            // Refresh roles and permissions from the database.
            UsernamePasswordAuthenticationToken refreshedAuthentication =
                    new UsernamePasswordAuthenticationToken(
                            currentUser,
                            null,
                            currentUser.getAuthorities()
                    );

            refreshedAuthentication.setDetails(
                    authentication.getDetails()
            );

            SecurityContextHolder.getContext().setAuthentication(
                    refreshedAuthentication
            );

        } catch (UsernameNotFoundException exception) {

            SecurityContextHolder.clearContext();

            HttpSession session = request.getSession(false);

            if (session != null) {
                session.invalidate();
            }

            response.sendRedirect(
                    request.getContextPath() + "/login?account-disabled"
            );

            return;
        }

        filterChain.doFilter(request, response);
    }
}
