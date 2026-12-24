
package sarurasoko.service;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sarurasoko.entity.AdminPermission;
import sarurasoko.entity.User;
import sarurasoko.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // PUBLIC FARMER AND BUYER REGISTRATION
    @Transactional
    public User registerUser(User user) {

        String email = user.getEmail() == null
                ? ""
                : user.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "An account with this email already exists.");
        }

        if (user.getRole() != User.Role.FARMER
                && user.getRole() != User.Role.BUYER) {
            throw new IllegalArgumentException(
                    "Only Farmer and Buyer accounts can register here.");
        }

        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    // ALL PLATFORM USERS
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ALL ORDINARY ADMINISTRATORS
    public List<User> getAllAdministrators() {

        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == User.Role.ADMIN)
                .toList();
    }

    // PERMISSIONS THAT MAY BE ASSIGNED TO ORDINARY ADMINISTRATORS
    public Set<AdminPermission> getAssignableAdminPermissions() {

        EnumSet<AdminPermission> permissions =
                EnumSet.allOf(AdminPermission.class);

        // Administrator management remains a Super Admin responsibility.
        permissions.remove(AdminPermission.ADMIN_MANAGEMENT);

        return permissions;
    }

    // CREATE AN ADMINISTRATOR
    @Transactional
    public User createAdministrator(
            String fullName,
            String email,
            String phone,
            String location,
            String temporaryPassword,
            Set<AdminPermission> permissions) {

        String cleanName = fullName == null ? "" : fullName.trim();

        String cleanEmail = email == null
                ? ""
                : email.trim().toLowerCase();

        String cleanPhone = phone == null ? "" : phone.trim();

        String cleanLocation = location == null ? "" : location.trim();

        if (cleanName.isBlank()
                || cleanEmail.isBlank()
                || cleanPhone.isBlank()
                || cleanLocation.isBlank()) {

            throw new IllegalArgumentException(
                    "Please complete all administrator details.");
        }

        if (temporaryPassword == null
                || temporaryPassword.length() < 10) {

            throw new IllegalArgumentException(
                    "The temporary password must contain at least 10 characters.");
        }

        if (userRepository.existsByEmail(cleanEmail)) {

            throw new IllegalArgumentException(
                    "An account with this email already exists.");
        }

        // Safely create an empty permission set when none are selected.
        Set<AdminPermission> assignedPermissions =
                EnumSet.noneOf(AdminPermission.class);

        if (permissions != null) {
            assignedPermissions.addAll(permissions);
        }

        if (!getAssignableAdminPermissions()
                .containsAll(assignedPermissions)) {

            throw new IllegalArgumentException(
                    "One or more selected permissions cannot be assigned to an ordinary administrator.");
        }

        User administrator = new User();

        administrator.setFullName(cleanName);
        administrator.setEmail(cleanEmail);
        administrator.setPhone(cleanPhone);
        administrator.setLocation(cleanLocation);

        administrator.setPassword(
                passwordEncoder.encode(temporaryPassword));

        administrator.setRole(User.Role.ADMIN);
        administrator.setEnabled(true);
        administrator.setAdminPermissions(assignedPermissions);

        return userRepository.save(administrator);
    }

    // UPDATE AN ADMINISTRATOR'S PERMISSIONS
    @Transactional
    public User updateAdministratorPermissions(
            Long administratorId,
            Set<AdminPermission> permissions) {

        User administrator =
                findOrdinaryAdministrator(administratorId);

        // Safely create an empty permission set when none are selected.
        Set<AdminPermission> assignedPermissions =
                EnumSet.noneOf(AdminPermission.class);

        if (permissions != null) {
            assignedPermissions.addAll(permissions);
        }

        if (!getAssignableAdminPermissions()
                .containsAll(assignedPermissions)) {

            throw new IllegalArgumentException(
                    "One or more selected permissions cannot be assigned to an ordinary administrator.");
        }

        administrator.setAdminPermissions(assignedPermissions);

        return userRepository.save(administrator);
    }

    // ACTIVATE OR SUSPEND AN ADMINISTRATOR
    @Transactional
    public User updateAdministratorStatus(
            Long administratorId,
            boolean enabled) {

        User administrator =
                findOrdinaryAdministrator(administratorId);

        administrator.setEnabled(enabled);

        return userRepository.save(administrator);
    }

// SAFELY REMOVE AN ORDINARY ADMINISTRATOR'S ACCESS
  @Transactional
public void removeAdministratorAccess(Long administratorId) {

    User administrator = findOrdinaryAdministrator(administratorId);

    // Retain the administrator's account and historical records.
    // Disable future login.
    administrator.setEnabled(false);

    // Remove all assigned administrator permissions.
    administrator.setAdminPermissions(
            java.util.Collections.emptySet()
    );

    userRepository.save(administrator);
}

    // FIND AND VERIFY AN ORDINARY ADMINISTRATOR
    private User findOrdinaryAdministrator(Long administratorId) {

        User administrator = userRepository.findById(administratorId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Administrator account not found."));

        if (administrator.getRole() != User.Role.ADMIN) {

            throw new IllegalArgumentException(
                    "This operation is only available for ordinary administrator accounts.");
        }

        return administrator;
    }

    // EXISTING GENERAL USER STATUS MANAGEMENT
    @Transactional
    public User updateAccountStatus(Long userId, boolean enabled) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User account not found."));

        if (user.getRole() == User.Role.SUPER_ADMIN) {

            throw new IllegalArgumentException(
                    "System owner accounts cannot be suspended or modified here.");
        }

        user.setEnabled(enabled);

        return userRepository.save(user);
    }
}
