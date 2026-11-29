package local.pms.notificationservice.factory;

import local.pms.notificationservice.event.UserDetailsDto;
import local.pms.notificationservice.event.TaskCreatedEvent;
import local.pms.notificationservice.event.TaskAssignedEvent;
import local.pms.notificationservice.event.ProjectCreatedEvent;
import local.pms.notificationservice.event.UserDetailsCreatedEvent;

import local.pms.notificationservice.type.NotificationTypeType;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationFactoryTest {

    private final NotificationFactory factory = new NotificationFactory();

    @Test
    @DisplayName("welcome builds an unread WELCOME notification addressed to the auth user")
    void should_buildWelcomeNotification_when_userCreated() {
        var authUserId = UUID.randomUUID();
        var before = Instant.now();

        var notification = factory.welcome(new UserDetailsCreatedEvent(
                new UserDetailsDto("John", "Doe", "john@example.com", authUserId)));

        assertThat(notification.getUserId()).isEqualTo(authUserId);
        assertThat(notification.getType()).isEqualTo(NotificationTypeType.WELCOME);
        assertThat(notification.getTitle()).isEqualTo("Welcome to PMS!");
        assertThat(notification.getMessage())
                .isEqualTo("Hi John, your account has been created successfully. Start by creating your first project.");
        assertThat(notification.isRead()).isFalse();
        assertThat(notification.getCreatedAt()).isBetween(before, Instant.now());
    }

    @Test
    @DisplayName("projectCreated builds an unread PROJECT_CREATED notification for the owner")
    void should_buildProjectCreatedNotification_when_projectCreated() {
        var userId = UUID.randomUUID();

        var notification = factory.projectCreated(new ProjectCreatedEvent(UUID.randomUUID(), userId, "Apollo"));

        assertThat(notification.getUserId()).isEqualTo(userId);
        assertThat(notification.getType()).isEqualTo(NotificationTypeType.PROJECT_CREATED);
        assertThat(notification.getTitle()).isEqualTo("Project created");
        assertThat(notification.getMessage()).isEqualTo("Your project \"Apollo\" has been created successfully.");
        assertThat(notification.isRead()).isFalse();
        assertThat(notification.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("taskCreated builds an unread TASK_CREATED notification for the owner")
    void should_buildTaskCreatedNotification_when_taskCreated() {
        var userId = UUID.randomUUID();

        var notification = factory.taskCreated(new TaskCreatedEvent(UUID.randomUUID(), userId, "Write docs"));

        assertThat(notification.getUserId()).isEqualTo(userId);
        assertThat(notification.getType()).isEqualTo(NotificationTypeType.TASK_CREATED);
        assertThat(notification.getTitle()).isEqualTo("Task created");
        assertThat(notification.getMessage()).isEqualTo("Your task \"Write docs\" has been created successfully.");
        assertThat(notification.isRead()).isFalse();
        assertThat(notification.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("taskAssigned builds an unread TASK_ASSIGNED notification for the assignee")
    void should_buildTaskAssignedNotification_when_taskAssigned() {
        var assigneeId = UUID.randomUUID();

        var notification = factory.taskAssigned(new TaskAssignedEvent(UUID.randomUUID(), assigneeId, "Fix bug"));

        assertThat(notification.getUserId()).isEqualTo(assigneeId);
        assertThat(notification.getType()).isEqualTo(NotificationTypeType.TASK_ASSIGNED);
        assertThat(notification.getTitle()).isEqualTo("Task assigned");
        assertThat(notification.getMessage()).isEqualTo("You have been assigned to task \"Fix bug\".");
        assertThat(notification.isRead()).isFalse();
        assertThat(notification.getCreatedAt()).isNotNull();
    }
}
