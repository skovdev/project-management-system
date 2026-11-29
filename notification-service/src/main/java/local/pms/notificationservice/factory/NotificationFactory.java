package local.pms.notificationservice.factory;

import local.pms.notificationservice.entity.Notification;

import local.pms.notificationservice.event.TaskCreatedEvent;
import local.pms.notificationservice.event.TaskAssignedEvent;
import local.pms.notificationservice.event.ProjectCreatedEvent;
import local.pms.notificationservice.event.UserDetailsCreatedEvent;

import local.pms.notificationservice.type.NotificationTypeType;

import org.springframework.stereotype.Component;

import java.time.Instant;

import java.util.UUID;

/**
 * Factory that builds {@link Notification} entities from incoming domain events.
 * Centralises notification construction and user-facing message text so Kafka consumers
 * only receive, delegate and persist. A new notification type means one new method here.
 */
@Component
public class NotificationFactory {

    /**
     * Builds a WELCOME notification for a newly registered user.
     *
     * @param event the user-created event payload
     * @return a new unread WELCOME notification
     */
    public Notification welcome(UserDetailsCreatedEvent event) {
        var userDetails = event.userDetailsDto();
        return create(userDetails.authUserId(),
                NotificationTypeType.WELCOME,
                "Welcome to PMS!",
                "Hi " + userDetails.firstName() + ", your account has been created successfully. Start by creating your first project.");
    }

    /**
     * Builds a PROJECT_CREATED notification for the project owner.
     *
     * @param event the project-created event payload
     * @return a new unread PROJECT_CREATED notification
     */
    public Notification projectCreated(ProjectCreatedEvent event) {
        return create(event.userId(),
                NotificationTypeType.PROJECT_CREATED,
                "Project created",
                "Your project \"" + event.title() + "\" has been created successfully.");
    }

    /**
     * Builds a TASK_CREATED notification for the task owner.
     *
     * @param event the task-created event payload
     * @return a new unread TASK_CREATED notification
     */
    public Notification taskCreated(TaskCreatedEvent event) {
        return create(event.userId(),
                NotificationTypeType.TASK_CREATED,
                "Task created",
                "Your task \"" + event.title() + "\" has been created successfully.");
    }

    /**
     * Builds a TASK_ASSIGNED notification for the assignee.
     *
     * @param event the task-assigned event payload
     * @return a new unread TASK_ASSIGNED notification
     */
    public Notification taskAssigned(TaskAssignedEvent event) {
        return create(event.assigneeId(),
                NotificationTypeType.TASK_ASSIGNED,
                "Task assigned",
                "You have been assigned to task \"" + event.title() + "\".");
    }

    private Notification create(UUID userId, NotificationTypeType type, String title, String message) {
        var notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRead(false);
        notification.setCreatedAt(Instant.now());
        return notification;
    }
}
