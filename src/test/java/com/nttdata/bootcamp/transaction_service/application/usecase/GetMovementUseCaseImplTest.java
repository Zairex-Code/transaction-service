package com.nttdata.bootcamp.transaction_service.application.usecase;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nttdata.bootcamp.transaction_service.domain.model.Movement;
import com.nttdata.bootcamp.transaction_service.domain.model.MovementType;
import com.nttdata.bootcamp.transaction_service.domain.model.ProductType;
import com.nttdata.bootcamp.transaction_service.domain.port.output.MovementPersistencePort;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.subscribers.TestSubscriber;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit test suite for {@link GetMovementUseCaseImpl}.
 */
@ExtendWith(MockitoExtension.class)
class GetMovementUseCaseImplTest {

    @Mock
    private MovementPersistencePort movementPersistencePort;

    @InjectMocks
    private GetMovementUseCaseImpl getMovementUseCase;

    @Test
    @DisplayName("Should stream all movements belonging to a product")
    void findByProductId_WhenMovementsExist_ShouldStreamFlowable() {
        String productId = "ACC-001";
        Movement m1 = Movement.recorded(productId, ProductType.ACCOUNT, MovementType.DEPOSIT, 100.0);
        Movement m2 = Movement.recorded(productId, ProductType.ACCOUNT, MovementType.WITHDRAWAL, 50.0);

        when(movementPersistencePort.findByProductId(productId)).thenReturn(Flowable.just(m1, m2));

        TestSubscriber<Movement> testSubscriber = getMovementUseCase.findByProductId(productId).test();

        testSubscriber.assertValueCount(2);
        testSubscriber.assertComplete();

        verify(movementPersistencePort).findByProductId(productId);
    }

    @Test
    @DisplayName("Should stream latest N movements ordered by most recent first")
    void findLatestByProductId_ShouldReturnMostRecentFirst() {
        String productId = "ACC-001";
        LocalDateTime now = LocalDateTime.now();
        Movement oldest = Movement.builder()
                .productId(productId).productType(ProductType.ACCOUNT)
                .movementType(MovementType.DEPOSIT).amount(10.0)
                .createdAt(now.minusDays(2)).build();
        Movement middle = Movement.builder()
                .productId(productId).productType(ProductType.ACCOUNT)
                .movementType(MovementType.DEPOSIT).amount(20.0)
                .createdAt(now.minusDays(1)).build();
        Movement newest = Movement.builder()
                .productId(productId).productType(ProductType.ACCOUNT)
                .movementType(MovementType.DEPOSIT).amount(30.0)
                .createdAt(now).build();

        when(movementPersistencePort.findByProductId(productId))
                .thenReturn(Flowable.just(oldest, middle, newest));

        TestSubscriber<Movement> testSubscriber =
                getMovementUseCase.findLatestByProductId(productId, 2).test();

        testSubscriber.assertValues(newest, middle);
        testSubscriber.assertComplete();
    }

    @Test
    @DisplayName("Should stream all registered movements")
    void findAll_WhenMovementsExist_ShouldStreamAllMovements() {
        Movement m1 = Movement.recorded("ACC-001", ProductType.ACCOUNT, MovementType.DEPOSIT, 100.0);
        Movement m2 = Movement.recorded("CRE-001", ProductType.CREDIT, MovementType.PAYMENT, 200.0);

        when(movementPersistencePort.findAll()).thenReturn(Flowable.just(m1, m2));

        TestSubscriber<Movement> testSubscriber = getMovementUseCase.findAll().test();

        testSubscriber.assertValueCount(2);
        testSubscriber.assertComplete();

        verify(movementPersistencePort).findAll();
    }
}
