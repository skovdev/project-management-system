package local.pms.taskservice.kafka.producer;

import local.pms.taskservice.event.TaskCreatedEvent;

import org.springframework.kafka.core.KafkaTemplate;

import org.springframework.stereotype.Component;

/**
 * Publishes {@link TaskCreatedEvent} messages to the task-created Kafka topic.
 */
@Component
public class TaskCreatedProducer extends AbstractEventProducer<TaskCreatedEvent> {

    public TaskCreatedProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        super(kafkaTemplate);
    }

    @Override
    protected String eventName() {
        return "task-created";
    }

    @Override
    protected String describe(TaskCreatedEvent event) {
        return "taskId: " + event.taskId();
    }
}
