package local.pms.userservice.config.kafka;

import local.pms.userservice.dto.UserDetailsDto;
import local.pms.userservice.event.UserDetailsCreatedEvent;
import local.pms.userservice.event.UserDetailsDeletedEvent;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * auth-service consumes the compensation events by their logical type id; a raw class name from this
 * module would not resolve there and the Saga compensation would never run.
 */
class KafkaProducerConfigTest {

    private RecordHeaders serializeHeaders(Object event) {
        var serializer = new JsonSerializer<>();
        serializer.configure(new KafkaProducerConfig().producerConfig(), false);
        var headers = new RecordHeaders();
        serializer.serialize("topic", headers, event);
        return headers;
    }

    private String typeId(RecordHeaders headers) {
        return new String(headers.lastHeader("__TypeId__").value(), StandardCharsets.UTF_8);
    }

    @Test
    void creationFailedEventIsSentWithLogicalTypeId() {
        var event = new UserDetailsCreatedEvent(
                new UserDetailsDto("John", "Doe", "john@doe.com", UUID.randomUUID()));

        assertThat(typeId(serializeHeaders(event))).isEqualTo("userCreated");
    }

    @Test
    void deletionFailedEventIsSentWithLogicalTypeId() {
        assertThat(typeId(serializeHeaders(new UserDetailsDeletedEvent(UUID.randomUUID()))))
                .isEqualTo("userDeleted");
    }
}
