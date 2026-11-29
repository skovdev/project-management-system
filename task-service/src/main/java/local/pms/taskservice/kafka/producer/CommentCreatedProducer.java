package local.pms.taskservice.kafka.producer;

import local.pms.taskservice.event.CommentCreatedEvent;

import org.springframework.kafka.core.KafkaTemplate;

import org.springframework.stereotype.Component;

/**
 * Publishes {@link CommentCreatedEvent} messages to the comment-created Kafka topic.
 */
@Component
public class CommentCreatedProducer extends AbstractEventProducer<CommentCreatedEvent> {

    public CommentCreatedProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        super(kafkaTemplate);
    }

    @Override
    protected String eventName() {
        return "comment-created";
    }

    @Override
    protected String describe(CommentCreatedEvent event) {
        return "commentId: " + event.commentId() + " on taskId: " + event.taskId();
    }
}
