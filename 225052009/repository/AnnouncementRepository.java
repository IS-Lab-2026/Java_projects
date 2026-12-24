
package sarurasoko.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sarurasoko.entity.Announcement;
import sarurasoko.entity.Announcement.Audience;

public interface AnnouncementRepository
        extends JpaRepository<Announcement, Long> {

    @Query("""
            SELECT a
            FROM Announcement a
            WHERE a.active = true
              AND a.publishAt <= :now
              AND (a.expiresAt IS NULL OR a.expiresAt > :now)
              AND (
                    a.audience = :everyone
                    OR a.audience = :audience
                  )
            ORDER BY a.publishAt DESC
            """)
    List<Announcement> findVisibleAnnouncements(
            @Param("audience") Audience audience,
            @Param("everyone") Audience everyone,
            @Param("now") LocalDateTime now);

    List<Announcement> findAllByOrderByCreatedAtDesc();
}
