
package sarurasoko.service;

import sarurasoko.entity.SupportMessage;
import sarurasoko.entity.SupportRequest;
import sarurasoko.entity.User;
import sarurasoko.repository.SupportMessageRepository;
import sarurasoko.repository.SupportRequestRepository;
import sarurasoko.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class SupportRequestService {

    private final SupportRequestRepository supportRequestRepository;
    private final SupportMessageRepository supportMessageRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public SupportRequestService(
            SupportRequestRepository supportRequestRepository,
            SupportMessageRepository supportMessageRepository,
            UserRepository userRepository,
            NotificationService notificationService) {

        this.supportRequestRepository = supportRequestRepository;
        this.supportMessageRepository = supportMessageRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    // Submit a new customer support request.
    @Transactional
    public void submitRequest(
            String email, String subject, String message) {

        User user = findUser(email);

        SupportRequest request = new SupportRequest();
        request.setUser(user);
        request.setSubject(subject);
        request.setMessage(message);
        request.setStatus("OPEN");

        SupportRequest savedRequest =
                supportRequestRepository.save(request);

        // Notify active administrators.
        notifyActiveAdministrators(
                "New customer support request",
                user.getFullName()
                        + " submitted a support request: "
                        + savedRequest.getSubject(),
                savedRequest.getId(),
                "SUPPORT_REQUEST"
        );
    }

    // Retrieve support requests belonging to one customer.
    @Transactional(readOnly = true)
    public List<SupportRequest> getUserRequests(String email) {
        return supportRequestRepository
                .findByUser_EmailOrderByCreatedAtDesc(email);
    }

    // Retrieve all support requests for administrators.
    @Transactional(readOnly = true)
    public List<SupportRequest> getAllRequests() {
        return supportRequestRepository
                .findAllByOrderByCreatedAtDesc();
    }

    // Retrieve one conversation after checking permissions.
    @Transactional(readOnly = true)
    public SupportRequest getConversation(
            Long requestId, String email) {

        User currentUser = findUser(email);
        SupportRequest request = findRequest(requestId);

        if (!isAdministrator(currentUser)
                && !request.getUser().getEmail().equals(email)) {

            throw new SecurityException(
                    "You are not allowed to access this support conversation.");
        }

        return request;
    }

    // Retrieve conversation messages after checking permissions.
    @Transactional(readOnly = true)
    public List<SupportMessage> getConversationMessages(
            Long requestId, String email) {

        getConversation(requestId, email);

        return supportMessageRepository
                .findBySupportRequest_IdOrderByCreatedAtAsc(requestId);
    }

    // Send a reply as a customer or administrator.
    @Transactional
    public void sendReply(
            Long requestId, String email, String message) {

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Message cannot be empty.");
        }

        if (message.trim().length() > 3000) {
            throw new IllegalArgumentException(
                    "Message cannot exceed 3000 characters.");
        }

        User sender = findUser(email);
        SupportRequest request = findRequest(requestId);

        boolean administrator = isAdministrator(sender);

        if (!administrator
                && !request.getUser().getEmail().equals(email)) {

            throw new SecurityException(
                    "You are not allowed to reply to this conversation.");
        }

        SupportMessage reply = new SupportMessage();
        reply.setSupportRequest(request);
        reply.setSender(sender);
        reply.setMessage(message.trim());

        supportMessageRepository.save(reply);

        if (administrator) {

            request.setHandledBy(sender);
            request.setStatus("IN_PROGRESS");

            // Notify the customer.
            notificationService.createNotification(
                    request.getUser().getEmail(),
                    "Support team replied",
                    "An administrator has replied to your support request: "
                            + request.getSubject(),
                    sarurasoko.entity.Notification.NotificationType.SUPPORT_REPLY,
                    request.getId(),
                    "SUPPORT_REQUEST"
            );

        } else {

            // A customer reply reopens the request for attention.
            request.setStatus("OPEN");

            notifyAssignedAdministratorOrAll(
                    request,
                    "Customer replied to a support request",
                    sender.getFullName()
                            + " replied to: "
                            + request.getSubject()
            );
        }

        supportRequestRepository.save(request);
    }

    // Allow administrators to update support request status.
    @Transactional
    public void updateStatus(
            Long requestId, String email, String status) {

        User administrator = findUser(email);

        requireAdministrator(administrator);

        if (status == null
                || !(status.equals("OPEN")
                || status.equals("IN_PROGRESS")
                || status.equals("RESOLVED"))) {

            throw new IllegalArgumentException(
                    "Invalid support request status.");
        }

        SupportRequest request = findRequest(requestId);
        request.setStatus(status);

        supportRequestRepository.save(request);
    }

    // Assign a support request to the current administrator.
    @Transactional
    public void assignToAdministrator(
            Long requestId, String email) {

        User administrator = findUser(email);

        requireAdministrator(administrator);

        SupportRequest request = findRequest(requestId);

        request.setHandledBy(administrator);

        if ("OPEN".equals(request.getStatus())) {
            request.setStatus("IN_PROGRESS");
        }

        supportRequestRepository.save(request);
    }

    // Notify all active ADMIN and SUPER_ADMIN accounts.
    private void notifyActiveAdministrators(
            String title,
            String message,
            Long requestId,
            String relatedEntityType) {

        List<User> administrators = new ArrayList<>();

        administrators.addAll(
                userRepository.findByRoleAndEnabledTrue(
                        User.Role.ADMIN));

        administrators.addAll(
                userRepository.findByRoleAndEnabledTrue(
                        User.Role.SUPER_ADMIN));

        for (User administrator : administrators) {

            notificationService.createNotification(
                    administrator.getEmail(),
                    title,
                    message,
                    sarurasoko.entity.Notification.NotificationType.NEW_SUPPORT_REQUEST,
                    requestId,
                    relatedEntityType
            );
        }
    }

    // Notify the assigned administrator, or all active administrators
    // when nobody has been assigned.
    private void notifyAssignedAdministratorOrAll(
            SupportRequest request,
            String title,
            String message) {

        User assignedAdministrator = request.getHandledBy();

        if (assignedAdministrator != null
                && assignedAdministrator.isEnabled()
                && isAdministrator(assignedAdministrator)) {

            notificationService.createNotification(
                    assignedAdministrator.getEmail(),
                    title,
                    message,
                    sarurasoko.entity.Notification.NotificationType.SUPPORT_REPLY,
                    request.getId(),
                    "SUPPORT_REQUEST"
            );

        } else {

            notifyActiveAdministrators(
                    title,
                    message,
                    request.getId(),
                    "SUPPORT_REQUEST"
            );
        }
    }

    private void requireAdministrator(User user) {

        if (!isAdministrator(user)) {
            throw new SecurityException(
                    "Only administrators can perform this action.");
        }
    }

    private User findUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "User account not found."));
    }

    private SupportRequest findRequest(Long requestId) {

        return supportRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Support request not found."));
    }

    private boolean isAdministrator(User user) {

        return user.getRole() == User.Role.ADMIN
                || user.getRole() == User.Role.SUPER_ADMIN;
    }
}
