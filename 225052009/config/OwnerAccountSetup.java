
package sarurasoko.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

import sarurasoko.entity.User;
import sarurasoko.repository.UserRepository;

@Component
public class OwnerAccountSetup implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${sarurasoko.owner.email:}")
    private String email;

    @Value("${sarurasoko.owner.password:}")
    private String password;

    @Value("${sarurasoko.owner.full-name:}")
    private String fullName;

    @Value("${sarurasoko.owner.phone:}")
    private String phone;

    @Value("${sarurasoko.owner.location:}")
    private String location;

    public OwnerAccountSetup(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        boolean configured =
                StringUtils.hasText(email)
                || StringUtils.hasText(password)
                || StringUtils.hasText(fullName)
                || StringUtils.hasText(phone)
                || StringUtils.hasText(location);

        if (!configured) {
            return;
        }

        if (!StringUtils.hasText(email)
                || !StringUtils.hasText(password)
                || !StringUtils.hasText(fullName)
                || !StringUtils.hasText(phone)
                || !StringUtils.hasText(location)) {
            throw new IllegalStateException(
                    "All five SUPER_ADMIN setup settings are required.");
        }

        if (userRepository.existsByRole(User.Role.SUPER_ADMIN)) {
            System.out.println(
                    "A SUPER_ADMIN account already exists. Setup skipped.");
            return;
        }

        if (userRepository.existsByEmail(email.trim())) {
            throw new IllegalStateException(
                    "The owner email already belongs to another account.");
        }

        User owner = new User();
        owner.setFullName(fullName.trim());
        owner.setEmail(email.trim());
        owner.setPhone(phone.trim());
        owner.setLocation(location.trim());
        owner.setPassword(passwordEncoder.encode(password));
        owner.setRole(User.Role.SUPER_ADMIN);

        userRepository.save(owner);

        System.out.println(
                "Initial SUPER_ADMIN account created successfully.");
    }
}
