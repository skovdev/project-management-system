package local.pms.taskservice.kafka.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.core.KafkaTemplate;

/**
 * Template Method base for Kafka event producers. {@link #send(String, Object)} fixes the
 * publishing algorithm (log → async send → log outcome); subclasses only supply the hooks
 * {@link #eventName()} and {@link #describe(Object)}. The send never blocks: a failed publish
 * is logged with its topic rather than propagated to the caller.
 *
 * @param <E> the event payload type
 */
public abstract class AbstractEventProducer<E> {

    /** Logger bound to the concrete subclass so log categories stay per producer. */
    protected final Logger log = LoggerFactory.getLogger(getClass());

    private final KafkaTemplate<String, Object> kafkaTemplate;

    protected AbstractEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Sends the event to the given topic asynchronously and logs the outcome.
     *
     * @param topic the target topic name
     * @param event the event payload
     */
    public final void send(String topic, E event) {
        log.info("Publishing {} event for {} to topic: {}", eventName(), describe(event), topic);
        kafkaTemplate.send(topic, event).whenComplete((result, exception) -> logResult(topic, exception));
    }

    /**
     * @return the kebab-case event name used in log messages, e.g. {@code "task-created"}
     */
    protected abstract String eventName();

    /**
     * @param event the event being published
     * @return a short identifying description for log messages, e.g. {@code "taskId: <id>"}
     */
    protected abstract String describe(E event);

    private void logResult(String topic, Throwable exception) {
        if (exception != null) {
            log.error("Failed to publish {} event to topic: {}", eventName(), topic, exception);
        } else {
            log.info("Published {} event successfully to topic: {}", eventName(), topic);
        }
    }
}
