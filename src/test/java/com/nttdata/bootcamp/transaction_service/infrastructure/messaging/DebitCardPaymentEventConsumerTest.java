package com.nttdata.bootcamp.transaction_service.infrastructure.messaging;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nttdata.bootcamp.transaction_service.domain.event.DebitCardPaymentEvent;
import com.nttdata.bootcamp.transaction_service.domain.model.Movement;
import com.nttdata.bootcamp.transaction_service.domain.model.MovementType;
import com.nttdata.bootcamp.transaction_service.domain.model.ProductType;
import com.nttdata.bootcamp.transaction_service.domain.port.input.RecordMovementUseCase;
import io.reactivex.rxjava3.core.Single;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit test suite for {@link DebitCardPaymentEventConsumer}.
 */
@ExtendWith(MockitoExtension.class)
class DebitCardPaymentEventConsumerTest {

    @Mock
    private RecordMovementUseCase recordMovementUseCase;

    @Test
    @DisplayName("Should record a WITHDRAWAL movement from a valid event payload")
    void onEvent_WhenValidPayload_ShouldRecordMovement() throws Exception {
        ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
        DebitCardPaymentEvent event = new DebitCardPaymentEvent("ACC-001", "CARD-001", 50.0, 0L);
        String payload = mapper.writeValueAsString(event);

        when(recordMovementUseCase.execute(any(Movement.class)))
                .thenReturn(Single.just(Movement.recorded("ACC-001", ProductType.ACCOUNT,
                        MovementType.WITHDRAWAL, 50.0)));

        DebitCardPaymentEventConsumer consumer =
                new DebitCardPaymentEventConsumer(recordMovementUseCase, mapper);
        consumer.onEvent(payload);

        verify(recordMovementUseCase).execute(any(Movement.class));
    }
}
