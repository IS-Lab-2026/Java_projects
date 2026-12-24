
package sarurasoko.service;

import sarurasoko.entity.Notification;
import sarurasoko.entity.User;
import sarurasoko.repository.NotificationRepository;
import sarurasoko.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void createNotification(
            String recipientEmail,
            String title,
            String message,
            Notification.NotificationType type,
            Long relatedEntityId,
            String relatedEntityType) {

        User recipient = userRepository.findByEmail(recipientEmail)
                .orElseThrow(() ->
                        new RuntimeException("Notification recipient not found."));

        Notification notification = new Notification();

        notification.setRecipient(recipient);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setRelatedEntityId(relatedEntityId);
        notification.setRelatedEntityType(relatedEntityType);

        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<Notification> getUserNotifications(String email) {

        return notificationRepository
                .findByRecipient_EmailOrderByCreatedAtDesc(email);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(String email) {

        return notificationRepository
                .countByRecipient_EmailAndReadFalse(email);
    }

    @Transactional
    public void markAsRead(Long notificationId, String email) {

        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found."));

        if (!notification.getRecipient().getEmail().equals(email)) {
            throw new RuntimeException(
                    "You are not authorized to access this notification.");
        }

        notification.setRead(true);
    }

    @Transactional
    public void markAllAsRead(String email) {

        List<Notification> notifications = notificationRepository
                .findByRecipient_EmailAndReadFalseOrderByCreatedAtDesc(email);

        for (Notification notification : notifications) {
            notification.setRead(true);
        }
    }
}
