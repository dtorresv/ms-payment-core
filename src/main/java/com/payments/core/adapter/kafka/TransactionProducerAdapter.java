package com.payments.core.adapter.kafka;

import com.payments.core.application.port.out.TransactionEventPublisher;
import com.payments.core.config.property.KafkaProperties;
import com.payments.core.domain.TransactionEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionProducerAdapter implements TransactionEventPublisher {

    private final KafkaTemplate<String, TransactionEvent> kafkaTemplate;
    private final KafkaProperties kafkaProperties;

    @Override
    public void publish(TransactionEvent event) {
        String topic = kafkaProperties.getTransactionTopic();
        log.info("Publishing transaction {} to topic {}", event.getTransactionId(), topic);

        kafkaTemplate.send(topic, event.getTransactionId(), event)
                .whenComplete((result, throwable) -> {
                    if (throwable != null) {
                        log.error("Could not publish transaction {}: {}",
                                event.getTransactionId(), throwable.getMessage());
                    } else {
                        log.info("Transaction {} published to partition {}",
                                event.getTransactionId(),
                                result.getRecordMetadata().partition());
                    }
                });
    }
}
