
package sarurasoko.repository;

import sarurasoko.entity.SupportRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupportRequestRepository
        extends JpaRepository<SupportRequest, Long> {

    List<SupportRequest> findByUser_EmailOrderByCreatedAtDesc(String email);

    List<SupportRequest> findAllByOrderByCreatedAtDesc();
}
