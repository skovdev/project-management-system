package local.pms.authservice.config.kafka;

import local.pms.authservice.event.UserDetailsCreatedEvent;
import local.pms.authservice.event.UserDetailsDeletedEvent;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.SerializationUtils;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards the contract with user-service: it publishes compensation events with the logical type ids
 * {@code userCreated} / {@code userDeleted}, which must deserialize into auth-service's own event classes.
 */
class KafkaConsumerConfigTest {

    private static final String TYPE_ID_HEADER = "__TypeId__";

    private ErrorHandlingDeserializer<Object> newDeserializer() {
        var deserializer = new ErrorHandlingDeserializer<>();
        deserializer.configure(new KafkaConsumerConfig().consumerConfig(), false);
        return deserializer;
    }

    private RecordHeaders headers(String typeId) {
        var headers = new RecordHeaders();
        headers.add(TYPE_ID_HEADER, typeId.getBytes(StandardCharsets.UTF_8));
        return headers;
    }

    @Test
    void deserializesCreationFailedEventSentByUserService() {
        var authUserId = UUID.randomUUID();
        var json = """
                {"userDetailsDto":{"firstName":"John","lastName":"Doe","email":"john@doe.com","authUserId":"%s"}}
                """.formatted(authUserId);

        var result = newDeserializer().deserialize("user-details-creation-failed", headers("userCreated"),
                json.getBytes(StandardCharsets.UTF_8));

        assertThat(result).isInstanceOf(UserDetailsCreatedEvent.class);
        assertThat(((UserDetailsCreatedEvent) result).userDetailsDto().authUserId()).isEqualTo(authUserId);
    }

    @Test
    void deserializesDeletionFailedEventSentByUserService() {
        var authUserId = UUID.randomUUID();
        var json = "{\"authUserId\":\"%s\"}".formatted(authUserId);

        var result = newDeserializer().deserialize("user-details-deletion-failed", headers("userDeleted"),
                json.getBytes(StandardCharsets.UTF_8));

        assertThat(result).isEqualTo(new UserDetailsDeletedEvent(authUserId));
    }

    @Test
    void undeserializableRecordIsHandedToErrorHandlerInsteadOfThrowing() {
        var headers = headers("local.pms.userservice.event.UserDetailsCreatedEvent");

        var result = newDeserializer().deserialize("user-details-creation-failed", headers,
                "{}".getBytes(StandardCharsets.UTF_8));

        assertThat(result).isNull();
        assertThat(headers.lastHeader(SerializationUtils.VALUE_DESERIALIZER_EXCEPTION_HEADER)).isNotNull();
    }
}
