package com.payments.core.adapter.kafka;

import com.payments.core.config.property.KafkaProperties;
import com.payments.core.domain.TransactionEvent;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("TransactionProducerAdapter")
@ExtendWith(MockitoExtension.class)
class TransactionProducerAdapterTest {

    private static final String TOPIC = "payments.transaction.created";

    @Mock
    private KafkaTemplate<String, TransactionEvent> kafkaTemplate;

    private TransactionProducerAdapter adapter;

    @BeforeEach
    void setUp() {
        KafkaProperties properties = new KafkaProperties();
        properties.setTransactionTopic(TOPIC);
        adapter = new TransactionProducerAdapter(kafkaTemplate, properties);
    }

    @Test
    @DisplayName("publishes to the configured topic using the transaction id as key")
    void shouldPublishWithTransactionIdKey() {
        TransactionEvent event = TransactionEvent.of("TRX-1", 4321L);
        when(kafkaTemplate.send(eq(TOPIC), eq("TRX-1"), any(TransactionEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(successResult(event)));

        adapter.publish(event);

        verify(kafkaTemplate, times(1)).send(TOPIC, "TRX-1", event);
    }

    @Test
    @DisplayName("does not propagate broker failures")
    void shouldNotPropagateBrokerFailure() {
        TransactionEvent event = TransactionEvent.of("TRX-2", 4321L);
        CompletableFuture<SendResult<String, TransactionEvent>> failed = new CompletableFuture<>();
        failed.completeExceptionally(new IllegalStateException("broker down"));

        when(kafkaTemplate.send(eq(TOPIC), eq("TRX-2"), any(TransactionEvent.class)))
                .thenReturn(failed);

        assertDoesNotThrow(() -> adapter.publish(event));
    }

    private SendResult<String, TransactionEvent> successResult(TransactionEvent event) {
        RecordMetadata metadata = new RecordMetadata(
                new TopicPartition(TOPIC, 0), 0L, 0, 0L, 0, 0);
        return new SendResult<>(
                new org.apache.kafka.clients.producer.ProducerRecord<>(
                        TOPIC, event.getTransactionId(), event),
                metadata);
    }
}
