package local.pms.taskservice.kafka.producer;

import local.pms.taskservice.event.TaskAssignedEvent;

import org.springframework.kafka.core.KafkaTemplate;

import org.springframework.stereotype.Component;

/**
 * Publishes {@link TaskAssignedEvent} messages to the task-assigned Kafka topic.
 */
@Component
public class TaskAssignedProducer extends AbstractEventProducer<TaskAssignedEvent> {

    public TaskAssignedProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        super(kafkaTemplate);
    }

    @Override
    protected String eventName() {
        return "task-assigned";
    }

    @Override
    protected String describe(TaskAssignedEvent event) {
        return "taskId: " + event.taskId();
    }
}
