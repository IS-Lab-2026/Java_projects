
package sarurasoko.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sarurasoko.entity.AdminPermission;
import sarurasoko.entity.Announcement;
import sarurasoko.entity.Announcement.Audience;
import sarurasoko.entity.AnnouncementRead;
import sarurasoko.entity.User;
import sarurasoko.repository.AnnouncementReadRepository;
import sarurasoko.repository.AnnouncementRepository;
import sarurasoko.repository.UserRepository;

@Service
@Transactional
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final AnnouncementReadRepository announcementReadRepository;
    private final UserRepository userRepository;

    public AnnouncementService(
            AnnouncementRepository announcementRepository,
            AnnouncementReadRepository announcementReadRepository,
            UserRepository userRepository) {

        this.announcementRepository = announcementRepository;
        this.announcementReadRepository = announcementReadRepository;
        this.userRepository = userRepository;
    }

    // =========================================================
    // AUTHORIZATION
    // =========================================================

    private User requireAnnouncementManager(String email) {

        User administrator = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Administrator account not found."));

        if (administrator.getRole() == User.Role.SUPER_ADMIN) {
            return administrator;
        }

        if (administrator.getRole() != User.Role.ADMIN
                || administrator.getAdminPermissions() == null
                || !administrator.getAdminPermissions().contains(
                        AdminPermission.ANNOUNCEMENT_MANAGEMENT)) {

            throw new SecurityException(
                    "You do not have permission to manage announcements.");
        }

        return administrator;
    }

    // =========================================================
    // CREATE ANNOUNCEMENT
    // =========================================================

    public Announcement createAnnouncement(
            String email,
            String title,
            String message,
            Audience audience,
            String imagePath,
            LocalDateTime publishAt,
            LocalDateTime expiresAt) {

        User administrator = requireAnnouncementManager(email);

        validateAnnouncement(
                title, message, audience, publishAt, expiresAt);

        Announcement announcement = new Announcement();

        announcement.setTitle(title.trim());
        announcement.setMessage(message.trim());
        announcement.setAudience(audience);
        announcement.setImagePath(
                imagePath == null || imagePath.isBlank()
                        ? null : imagePath.trim());
        announcement.setPublishAt(publishAt);
        announcement.setExpiresAt(expiresAt);
        announcement.setActive(true);
        announcement.setCreatedBy(administrator);

        return announcementRepository.save(announcement);
    }

    // =========================================================
    // CUSTOMER ANNOUNCEMENT VISIBILITY
    // =========================================================

    @Transactional(readOnly = true)
    public List<Announcement> getVisibleAnnouncements(
            Audience audience) {

        return announcementRepository.findVisibleAnnouncements(
                audience,
                Audience.EVERYONE,
                LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<Announcement> getUnreadAnnouncements(
            String email,
            Audience audience) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "User account not found."));

        return getVisibleAnnouncements(audience).stream()
                .filter(announcement ->
                        !announcementReadRepository
                                .existsByAnnouncement_IdAndUser_Id(
                                        announcement.getId(),
                                        user.getId()))
                .toList();
    }

    public void markAnnouncementAsRead(
            String email,
            Long announcementId,
            Audience audience) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "User account not found."));

        Announcement announcement = getVisibleAnnouncements(audience)
                .stream()
                .filter(item ->
                        item.getId().equals(announcementId))
                .findFirst()
                .orElseThrow(() ->
                        new SecurityException(
                                "This announcement is not available to you."));

        boolean alreadyRead =
                announcementReadRepository
                        .existsByAnnouncement_IdAndUser_Id(
                                announcement.getId(),
                                user.getId());

        if (!alreadyRead) {
            AnnouncementRead acknowledgement = new AnnouncementRead();
            acknowledgement.setAnnouncement(announcement);
            acknowledgement.setUser(user);

            announcementReadRepository.save(acknowledgement);
        }
    }

    // =========================================================
    // ADMIN: VIEW ALL ANNOUNCEMENTS
    // =========================================================

    @Transactional(readOnly = true)
    public List<Announcement> getAllAnnouncements(String email) {

        requireAnnouncementManager(email);

        return announcementRepository
                .findAllByOrderByCreatedAtDesc();
    }

    // =========================================================
    // ADMIN: ACTIVATE / DEACTIVATE ANNOUNCEMENT
    // =========================================================

    public Announcement updateAnnouncementStatus(
            String email,
            Long announcementId,
            boolean active) {

        requireAnnouncementManager(email);

        Announcement announcement = announcementRepository
                .findById(announcementId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Announcement not found."));

        announcement.setActive(active);

        return announcementRepository.save(announcement);
    }

    // =========================================================
    // VALIDATION
    // =========================================================

    private void validateAnnouncement(
            String title,
            String message,
            Audience audience,
            LocalDateTime publishAt,
            LocalDateTime expiresAt) {

        if (title == null || title.isBlank()
                || title.trim().length() > 150) {

            throw new IllegalArgumentException(
                    "Title is required and must not exceed 150 characters.");
        }

        if (message == null || message.isBlank()
                || message.trim().length() > 5000) {

            throw new IllegalArgumentException(
                    "Message is required and must not exceed 5000 characters.");
        }

        if (audience == null) {
            throw new IllegalArgumentException(
                    "Please select an announcement audience.");
        }

        if (publishAt == null) {
            throw new IllegalArgumentException(
                    "Publication date is required.");
        }

        if (expiresAt != null && !expiresAt.isAfter(publishAt)) {
            throw new IllegalArgumentException(
                    "Expiry date must be later than publication date.");
        }
    }
}
