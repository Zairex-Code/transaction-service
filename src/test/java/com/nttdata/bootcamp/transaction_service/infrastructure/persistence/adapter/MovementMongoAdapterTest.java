package com.nttdata.bootcamp.transaction_service.infrastructure.persistence.adapter;

import static org.mockito.Mockito.when;

import com.nttdata.bootcamp.transaction_service.domain.model.Movement;
import com.nttdata.bootcamp.transaction_service.domain.model.MovementType;
import com.nttdata.bootcamp.transaction_service.domain.model.ProductType;
import com.nttdata.bootcamp.transaction_service.infrastructure.persistence.document.MovementDocument;
import com.nttdata.bootcamp.transaction_service.infrastructure.persistence.mapper.MovementPersistenceMapper;
import com.nttdata.bootcamp.transaction_service.infrastructure.persistence.repository.RxMovementRepository;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.observers.TestObserver;
import io.reactivex.rxjava3.subscribers.TestSubscriber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit test suite for {@link MovementMongoAdapter}.
 */
@ExtendWith(MockitoExtension.class)
class MovementMongoAdapterTest {

    @Mock private RxMovementRepository repository;
    @Mock private MovementPersistenceMapper mapper;

    @InjectMocks
    private MovementMongoAdapter adapter;

    private Movement movement;
    private MovementDocument document;

    @BeforeEach
    void setUp() {
        movement = Movement.recorded("ACC-001", ProductType.ACCOUNT, MovementType.DEPOSIT, 50.0);
        document = MovementDocument.builder()
                .id("MOV-001")
                .productId("ACC-001")
                .productType(ProductType.ACCOUNT)
                .movementType(MovementType.DEPOSIT)
                .amount(50.0)
                .build();
    }

    @Test
    @DisplayName("Should save a movement")
    void save_ShouldPersistMovement() {
        when(mapper.toDocument(movement)).thenReturn(document);
        when(repository.save(document)).thenReturn(Single.just(document));
        when(mapper.toDomain(document)).thenReturn(movement);

        TestObserver<Movement> observer = adapter.save(movement).test();
        observer.assertValue(movement);
        observer.assertComplete();
    }

    @Test
    @DisplayName("Should stream movements by product id")
    void findByProductId_ShouldStreamMovements() {
        when(repository.findByProductId("ACC-001")).thenReturn(Flowable.just(document));
        when(mapper.toDomain(document)).thenReturn(movement);

        TestSubscriber<Movement> subscriber = adapter.findByProductId("ACC-001").test();
        subscriber.assertValue(movement);
    }

    @Test
    @DisplayName("Should stream all movements")
    void findAll_ShouldStreamAllMovements() {
        when(repository.findAll()).thenReturn(Flowable.just(document));
        when(mapper.toDomain(document)).thenReturn(movement);

        TestSubscriber<Movement> subscriber = adapter.findAll().test();
        subscriber.assertValue(movement);
    }
}
