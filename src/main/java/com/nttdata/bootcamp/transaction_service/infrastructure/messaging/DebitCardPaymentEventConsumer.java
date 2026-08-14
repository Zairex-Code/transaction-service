package com.nttdata.bootcamp.transaction_service.infrastructure.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nttdata.bootcamp.transaction_service.domain.event.DebitCardPaymentEvent;
import com.nttdata.bootcamp.transaction_service.domain.model.Movement;
import com.nttdata.bootcamp.transaction_service.domain.model.MovementType;
import com.nttdata.bootcamp.transaction_service.domain.model.ProductType;
import com.nttdata.bootcamp.transaction_service.domain.port.input.RecordMovementUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer that turns debit card payment events into movement ledger entries.
 * <p>
 * Technical & Business Rules:
 * - Consumes the {@code debit-card-payments} topic emitted by account-service.
 * - Maps the event to a WITHDRAWAL movement on the debited account (event-driven recording).
 * </p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DebitCardPaymentEventConsumer {

    private final RecordMovementUseCase recordMovementUseCase;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "debit-card-payments", groupId = "transaction-service")
    public void onEvent(String payload) {
        log.debug("Received debit-card-payments event: {}", payload);
        try {
            DebitCardPaymentEvent event = objectMapper.readValue(payload, DebitCardPaymentEvent.class);
            Movement movement = Movement.recorded(
                    event.accountId(), ProductType.ACCOUNT, MovementType.WITHDRAWAL, event.amount());
            recordMovementUseCase.execute(movement).subscribe(
                    saved -> log.info("Movement recorded from debit card event. ID: {}", saved.getId()),
                    error -> log.error("Failed to record movement from event. Error: {}", error.getMessage()));
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize debit-card-payments event. Error: {}", e.getMessage());
        }
    }
}
