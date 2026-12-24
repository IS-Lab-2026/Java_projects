
package sarurasoko.repository;

import sarurasoko.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRole(User.Role role);

    long countByRole(User.Role role);

    // Retrieve all enabled users belonging to a specific role.
    List<User> findByRoleAndEnabledTrue(User.Role role);
}
