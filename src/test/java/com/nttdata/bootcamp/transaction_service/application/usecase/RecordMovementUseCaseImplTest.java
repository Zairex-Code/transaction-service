package com.nttdata.bootcamp.transaction_service.application.usecase;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nttdata.bootcamp.transaction_service.domain.model.Movement;
import com.nttdata.bootcamp.transaction_service.domain.model.MovementType;
import com.nttdata.bootcamp.transaction_service.domain.model.ProductType;
import com.nttdata.bootcamp.transaction_service.domain.port.output.MovementPersistencePort;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.observers.TestObserver;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit test suite for {@link RecordMovementUseCaseImpl}.
 */
@ExtendWith(MockitoExtension.class)
class RecordMovementUseCaseImplTest {

    @Mock
    private MovementPersistencePort movementPersistencePort;

    @InjectMocks
    private RecordMovementUseCaseImpl recordMovementUseCase;

    @Test
    @DisplayName("Should record movement successfully when payload is valid")
    void execute_WhenValidPayload_ShouldReturnRecordedMovement() {
        Movement movement = Movement.recorded("ACC-001", ProductType.ACCOUNT, MovementType.DEPOSIT, 100.0);
        Movement savedMovement = movement.toBuilder().id("MOV-001").build();

        when(movementPersistencePort.save(any(Movement.class))).thenReturn(Single.just(savedMovement));

        TestObserver<Movement> testObserver = recordMovementUseCase.execute(movement).test();

        testObserver.assertValue(m -> m.getId().equals("MOV-001")
                && m.getMovementType() == MovementType.DEPOSIT);
        testObserver.assertComplete();

        verify(movementPersistencePort).save(any(Movement.class));
    }

    @Test
    @DisplayName("Should emit error when movement payload is null")
    void execute_WhenNullPayload_ShouldEmitIllegalArgumentException() {
        TestObserver<Movement> testObserver = recordMovementUseCase.execute(null).test();

        testObserver.assertError(throwable -> throwable instanceof IllegalArgumentException
                && throwable.getMessage().equals("Movement payload cannot be null"));

        verify(movementPersistencePort, never()).save(any());
    }

    @Test
    @DisplayName("Should emit error when movement amount is not positive")
    void execute_WhenAmountIsNotPositive_ShouldEmitIllegalArgumentException() {
        Movement movement = Movement.recorded("ACC-001", ProductType.ACCOUNT, MovementType.DEPOSIT, 0.0);

        TestObserver<Movement> testObserver = recordMovementUseCase.execute(movement).test();

        testObserver.assertError(throwable -> throwable instanceof IllegalArgumentException
                && throwable.getMessage().contains("greater than zero"));

        verify(movementPersistencePort, never()).save(any());
    }
}
