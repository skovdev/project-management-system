package local.pms.notificationservice.kafka.consumer;

import local.pms.notificationservice.constant.KafkaConstants;

import local.pms.notificationservice.factory.NotificationFactory;

import local.pms.notificationservice.event.UserDetailsCreatedEvent;

import local.pms.notificationservice.service.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Kafka consumer that listens to the {@code user-details-creation} topic and creates
 * a WELCOME notification for every newly registered user.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserCreatedConsumer {

    private final NotificationService notificationService;
    private final NotificationFactory notificationFactory;

    /**
     * Processes a {@link UserDetailsCreatedEvent} and persists a WELCOME notification.
     * Idempotency is not enforced at the consumer level; duplicate messages produce duplicate
     * notifications which are harmless — the user simply sees more than one welcome entry
     * and can dismiss them.
     *
     * @param event the user-created event payload
     */
    @KafkaListener(
            topics = KafkaConstants.Topics.USER_DETAILS_CREATION_TOPIC,
            groupId = KafkaConstants.GroupIds.NOTIFICATION_USER_DETAILS_CREATION_GROUP_ID)
    public void onUserCreated(UserDetailsCreatedEvent event) {
        log.info("Received user-details-creation event. Topic: {} - Datetime: {}",
                KafkaConstants.Topics.USER_DETAILS_CREATION_TOPIC, LocalDateTime.now());

        var notification = notificationFactory.welcome(event);
        notificationService.save(notification);

        log.info("WELCOME notification created for authUserId: {}", event.userDetailsDto().authUserId());
    }
}
