
package sarurasoko.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import sarurasoko.entity.AdminPermission;
import sarurasoko.entity.User;
import sarurasoko.repository.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "No account found with this email."
                        ));

        Set<GrantedAuthority> authorities = new HashSet<>();

        // Preserve the existing account role.
        authorities.add(
                new SimpleGrantedAuthority(
                        "ROLE_" + user.getRole().name()
                )
        );

        // Super Admin automatically receives every permission.
        if (user.getRole() == User.Role.SUPER_ADMIN) {

            for (AdminPermission permission : AdminPermission.values()) {
                authorities.add(
                        new SimpleGrantedAuthority(permission.name())
                );
            }
        }

        // Ordinary administrators receive only assigned permissions.
        else if (user.getRole() == User.Role.ADMIN) {

            for (AdminPermission permission : user.getAdminPermissions()) {
                authorities.add(
                        new SimpleGrantedAuthority(permission.name())
                );
            }
        }

        // Build Spring Security account with the actual database status.
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(authorities)
                .disabled(!user.isEnabled())
                .build();
    }
}
