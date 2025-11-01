package MSD.management_student_project.controller;

import MSD.management_student_project.entity.Notification;
import MSD.management_student_project.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@CrossOrigin(origins = "http://localhost:3000",
        allowedHeaders = "*",
        allowCredentials = "true")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Get all notifications for the current user
     */
    @GetMapping
    public ResponseEntity<List<Notification>> getMyNotifications(Principal principal) {
        List<Notification> notifications = notificationService.getUserNotifications(principal);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Get unread notifications count for the current user
     */
    @GetMapping("/unread/count")
    public ResponseEntity<Long> getUnreadCount(Principal principal) {
        long count = notificationService.getUnreadCount(principal);
        return ResponseEntity.ok(count);
    }

    /**
     * Mark a notification as read
     */
    @PatchMapping("/{id}/mark-read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id, Principal principal) {
        notificationService.markAsRead(id, principal);
        return ResponseEntity.ok().build();
    }

    /**
     * Mark all notifications as read for the current user
     */
    @PatchMapping("/mark-all-read")
    public ResponseEntity<Void> markAllAsRead(Principal principal) {
        notificationService.markAllAsRead(principal);
        return ResponseEntity.ok().build();
    }

    /**
     * Delete a notification
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id, Principal principal) {
        notificationService.deleteNotification(id, principal);
        return ResponseEntity.noContent().build();
    }

    /**
     * Clear all notifications for the current user
     */
    @DeleteMapping
    public ResponseEntity<Void> clearAllNotifications(Principal principal) {
        notificationService.clearAllNotifications(principal);
        return ResponseEntity.noContent().build();
    }
}
