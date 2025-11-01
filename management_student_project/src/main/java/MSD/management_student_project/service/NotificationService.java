package MSD.management_student_project.service;

import MSD.management_student_project.entity.Document;
import MSD.management_student_project.entity.Notification;
import MSD.management_student_project.entity.Task;
import MSD.management_student_project.entity.User;
import MSD.management_student_project.entity.AssigneeType;
import MSD.management_student_project.entity.UserRole;
import MSD.management_student_project.repository.NotificationRepository;
import MSD.management_student_project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    /**
     * Send notifications when a new task is created
     */
    @Async
    @Transactional
    public void notifyForNewTask(Task task) {
        List<User> targetUsers = findTargetUsers(task);
        if (targetUsers.isEmpty()) return;

        String message = String.format("%s%s",
            task.getTitle(),
            task.getAssigneeType() == AssigneeType.STUDENT ?
                " (for you)" :
                (task.getBatch() != null && !task.getBatch().equalsIgnoreCase("All") ?
                    " (for batch " + task.getBatch() + ")" : " (for all batches)")
        );

        createAndSaveNotifications(targetUsers, "task", "New Task Assigned", message, "/tasks");
    }

    /**
     * Send notifications when task status changes
     */
    @Async
    @Transactional
    public void notifyForTaskStatusChange(Task task) {
        List<User> targetUsers = findTargetUsers(task);
        if (targetUsers.isEmpty()) return;

        String status = task.isCompleted() ? "Completed" : "Pending";
        String message = String.format("%s marked as %s by faculty", task.getTitle(), status.toLowerCase());

        createAndSaveNotifications(targetUsers, "task_status", "Task " + status, message, "/tasks");
    }

    /**
     * Find users who should be notified about a task
     */
    private List<User> findTargetUsers(Task task) {
        if (task.getAssigneeType() == AssigneeType.STUDENT) {
            // Find the specific student
            return userRepository.findByStudentId(task.getStudentId())
                .map(List::of)
                .orElse(List.of());
        } else {
            // Find all students in the batch
            String userType = UserRole.ROLE_STUDENT.name();
            if (task.getBatch() == null || task.getBatch().equalsIgnoreCase("All")) {
                return userRepository.findByUserType(userType);
            }
            return userRepository.findByUserTypeAndBatchAndYearAndSection(
                userType,
                task.getBatch(),
                task.getYear(),
                task.getSection()
            );
        }
    }

    /**
     * Create and save notifications for multiple users
     */
    private void createAndSaveNotifications(List<User> users, String type, String title, String message, String link) {
        List<Notification> notifications = users.stream()
            .map(user -> {
                Notification notification = new Notification();
                notification.setUser(user);
                notification.setTask(user.getTasks().stream()
                    .filter(t -> t.getId().equals(notification.getTask() != null ? notification.getTask().getId() : null))
                    .findFirst()
                    .orElse(null));
                notification.setType(type);
                notification.setTitle(title);
                notification.setMessage(message);
                notification.setLink(link);
                return notification;
            })
            .toList();

        notificationRepository.saveAll(notifications);
    }

    /**
     * Get all notifications for a user
     */
    public List<Notification> getUserNotifications(Principal principal) {
        User user = userRepository.findByEmail(principal.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    /**
     * Get unread notifications count for a user
     */
    public long getUnreadNotificationCount(Principal principal) {
        User user = userRepository.findByEmail(principal.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        return notificationRepository.countByUserIdAndReadFalse(user.getId());
    }

    /**
     * Mark a notification as read
     */
    @Transactional
    public void markAsRead(Long notificationId, Principal principal) {
        User user = userRepository.findByEmail(principal.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        notificationRepository.findById(notificationId)
            .ifPresent(notification -> {
                if (notification.getUser().getId().equals(user.getId())) {
                    notification.setRead(true);
                    notificationRepository.save(notification);
                }
            });
    }

    /**
     * Mark all notifications as read for a user
     */
    @Transactional
    public void markAllAsRead(Principal principal) {
        User user = userRepository.findByEmail(principal.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        List<Notification> unread = notificationRepository.findByUserIdAndReadFalse(user.getId());
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }

    /**
     * Get unread notifications count (alias for getUnreadNotificationCount)
     */
    public long getUnreadCount(Principal principal) {
        return getUnreadNotificationCount(principal);
    }

    /**
     * Clear all notifications for the current user
     */
    @Transactional
    public void clearAllNotifications(Principal principal) {
        User user = userRepository.findByEmail(principal.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        notificationRepository.deleteByUserId(user.getId());
    }

    /**
     * Delete a specific notification if it belongs to the current user
     */
    @Transactional
    public void deleteNotification(Long id, Principal principal) {
        User user = userRepository.findByEmail(principal.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        notificationRepository.findById(id).ifPresent(notification -> {
            if (notification.getUser().getId().equals(user.getId())) {
                notificationRepository.delete(notification);
            }
        });
    }

    /**
     * Send notification when a new document is uploaded by a student
     */
    @Async
    @Transactional
    public void notifyForNewDocument(Document document) {
        if (document.getFaculty() == null) return;

        Notification notification = new Notification();
        notification.setUser(document.getFaculty());
        notification.setType("document_upload");
        notification.setTitle("New Document Submitted");
        notification.setMessage(String.format("%s has submitted a new document: %s", 
            document.getStudent().getFullName(), document.getTitle()));
        notification.setLink("/documents/" + document.getId());
        
        notificationRepository.save(notification);
    }

    /**
     * Send notification when document status is updated by faculty
     */
    @Async
    @Transactional
    public void notifyForDocumentStatusChange(Document document) {
        if (document.getStudent() == null) return;

        String status = document.getStatus();
        String statusText = status.substring(0, 1).toUpperCase() + status.substring(1).toLowerCase();
        
        Notification notification = new Notification();
        notification.setUser(document.getStudent());
        notification.setType("document_status");
        notification.setTitle("Document " + statusText);
        notification.setMessage(String.format("Your document '%s' has been %s", 
            document.getTitle(), status.toLowerCase()));
        notification.setLink("/documents/" + document.getId());
        
        notificationRepository.save(notification);
    }

    /**
     * Send notification when feedback is added to a document
     */
    @Async
    @Transactional
    public void notifyForDocumentFeedback(Document document) {
        if (document.getStudent() == null || document.getFeedback() == null) return;

        Notification notification = new Notification();
        notification.setUser(document.getStudent());
        notification.setType("document_feedback");
        notification.setTitle("Feedback on Document");
        notification.setMessage(String.format("You have received feedback on your document: %s", 
            document.getTitle()));
        notification.setLink("/documents/" + document.getId());
        
        notificationRepository.save(notification);
    }
}
