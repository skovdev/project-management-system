package local.pms.taskservice.kafka.producer;

import ch.qos.logback.classic.Logger;

import ch.qos.logback.classic.spi.ILoggingEvent;

import ch.qos.logback.core.read.ListAppender;

import local.pms.taskservice.constant.KafkaConstants;

import local.pms.taskservice.event.TaskAssignedEvent;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;

import org.mockito.junit.jupiter.MockitoExtension;

import org.slf4j.LoggerFactory;

import org.springframework.kafka.core.KafkaTemplate;

import org.springframework.kafka.support.SendResult;

import java.util.UUID;

import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TaskAssignedProducerTest {

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private TaskAssignedProducer producer;

    private ListAppender<ILoggingEvent> logAppender;

    @BeforeEach
    void attachLogAppender() {
        logAppender = new ListAppender<>();
        logAppender.start();
        ((Logger) LoggerFactory.getLogger(TaskAssignedProducer.class)).addAppender(logAppender);
    }

    @AfterEach
    void detachLogAppender() {
        ((Logger) LoggerFactory.getLogger(TaskAssignedProducer.class)).detachAppender(logAppender);
    }

    @Test
    @DisplayName("send publishes the event to the task-assigned topic and logs success")
    void should_sendEventAndLogSuccess_when_sendCalled() {
        var event = buildEvent();
        when(kafkaTemplate.send(any(String.class), any()))
                .thenReturn(CompletableFuture.completedFuture(new SendResult<>(null, null)));

        producer.send(KafkaConstants.Topics.TASK_ASSIGNED_TOPIC, event);

        verify(kafkaTemplate).send(KafkaConstants.Topics.TASK_ASSIGNED_TOPIC, event);
        assertThat(logAppender.list)
                .extracting(ILoggingEvent::getFormattedMessage)
                .contains("Publishing task-assigned event for taskId: " + event.taskId()
                                + " to topic: " + KafkaConstants.Topics.TASK_ASSIGNED_TOPIC,
                        "Published task-assigned event successfully to topic: " + KafkaConstants.Topics.TASK_ASSIGNED_TOPIC);
    }

    @Test
    @DisplayName("send logs the failure with the topic instead of crashing when the Kafka send fails")
    void should_logFailureWithTopic_when_kafkaSendFails() {
        var event = buildEvent();
        when(kafkaTemplate.send(any(String.class), any()))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("broker unavailable")));

        producer.send(KafkaConstants.Topics.TASK_ASSIGNED_TOPIC, event);

        assertThat(logAppender.list)
                .anySatisfy(loggingEvent -> {
                    assertThat(loggingEvent.getFormattedMessage())
                            .contains("Failed to publish task-assigned event")
                            .contains(KafkaConstants.Topics.TASK_ASSIGNED_TOPIC);
                    assertThat(loggingEvent.getThrowableProxy().getMessage()).isEqualTo("broker unavailable");
                });
    }

    private TaskAssignedEvent buildEvent() {
        return new TaskAssignedEvent(UUID.randomUUID(), UUID.randomUUID(), "Fix bug");
    }
}
