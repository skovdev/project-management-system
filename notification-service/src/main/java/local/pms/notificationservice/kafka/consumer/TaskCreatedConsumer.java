package local.pms.notificationservice.kafka.consumer;

import local.pms.notificationservice.constant.KafkaConstants;

import local.pms.notificationservice.factory.NotificationFactory;

import local.pms.notificationservice.event.TaskCreatedEvent;

import local.pms.notificationservice.service.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Kafka consumer that listens to the {@code task-created} topic and creates
 * a TASK_CREATED notification for the task owner.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TaskCreatedConsumer {

    private final NotificationService notificationService;
    private final NotificationFactory notificationFactory;

    /**
     * Processes a {@link TaskCreatedEvent} and persists a TASK_CREATED notification.
     *
     * @param event the task-created event payload
     */
    @KafkaListener(
            topics = KafkaConstants.Topics.TASK_CREATED_TOPIC,
            groupId = KafkaConstants.GroupIds.NOTIFICATION_TASK_CREATED_GROUP_ID)
    public void onTaskCreated(TaskCreatedEvent event) {
        log.info("Received task-created event. Topic: {} - Datetime: {}",
                KafkaConstants.Topics.TASK_CREATED_TOPIC, LocalDateTime.now());

        var notification = notificationFactory.taskCreated(event);
        notificationService.save(notification);

        log.info("TASK_CREATED notification created for userId: {}", event.userId());
    }
}
