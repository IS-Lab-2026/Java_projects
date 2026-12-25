
package sarurasoko.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import sarurasoko.entity.AnnouncementRead;

public interface AnnouncementReadRepository
        extends JpaRepository<AnnouncementRead, Long> {

    boolean existsByAnnouncement_IdAndUser_Id(
            Long announcementId,
            Long userId);
}
