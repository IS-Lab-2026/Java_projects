
package sarurasoko.repository;

import sarurasoko.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipient_EmailOrderByCreatedAtDesc(
            String email
    );

    List<Notification> findByRecipient_EmailAndReadFalseOrderByCreatedAtDesc(
            String email
    );

    long countByRecipient_EmailAndReadFalse(String email);
}
