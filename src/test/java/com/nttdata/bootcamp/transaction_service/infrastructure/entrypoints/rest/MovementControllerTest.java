package com.nttdata.bootcamp.transaction_service.infrastructure.entrypoints.rest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nttdata.bootcamp.transaction_service.domain.model.Movement;
import com.nttdata.bootcamp.transaction_service.domain.model.MovementType;
import com.nttdata.bootcamp.transaction_service.domain.model.ProductType;
import com.nttdata.bootcamp.transaction_service.domain.port.input.GetMovementUseCase;
import com.nttdata.bootcamp.transaction_service.domain.port.input.RecordMovementUseCase;
import com.nttdata.bootcamp.transaction_service.infrastructure.entrypoints.rest.dto.MovementRequestDto;
import com.nttdata.bootcamp.transaction_service.infrastructure.entrypoints.rest.dto.MovementResponseDto;
import com.nttdata.bootcamp.transaction_service.infrastructure.entrypoints.rest.mapper.MovementRestMapper;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.observers.TestObserver;
import io.reactivex.rxjava3.subscribers.TestSubscriber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit test suite for {@link MovementController} (direct instantiation).
 */
@ExtendWith(MockitoExtension.class)
class MovementControllerTest {

    @Mock private RecordMovementUseCase recordMovementUseCase;
    @Mock private GetMovementUseCase getMovementUseCase;
    @Mock private MovementRestMapper movementRestMapper;

    private MovementController controller;
    private Movement movement;
    private MovementResponseDto responseDto;

    @BeforeEach
    void setUp() {
        controller = new MovementController(recordMovementUseCase, getMovementUseCase, movementRestMapper);

        movement = Movement.recorded("ACC-001", ProductType.ACCOUNT, MovementType.DEPOSIT, 50.0);

        responseDto = MovementResponseDto.builder()
                .id("MOV-001")
                .productId("ACC-001")
                .productType(ProductType.ACCOUNT)
                .movementType(MovementType.DEPOSIT)
                .amount(50.0)
                .build();
    }

    @Test
    @DisplayName("Should record a movement")
    void recordMovement_ShouldReturnResponse() {
        MovementRequestDto request =
                new MovementRequestDto("ACC-001", ProductType.ACCOUNT, MovementType.DEPOSIT, 50.0);

        when(movementRestMapper.toDomain(request)).thenReturn(movement);
        when(recordMovementUseCase.execute(any(Movement.class))).thenReturn(Single.just(movement));
        when(movementRestMapper.toResponseDto(any(Movement.class))).thenReturn(responseDto);

        TestObserver<MovementResponseDto> observer = controller.recordMovement(request).test();

        observer.assertValue(responseDto);
        observer.assertComplete();

        verify(recordMovementUseCase).execute(any(Movement.class));
    }

    @Test
    @DisplayName("Should stream movements by product id")
    void getMovementsByProductId_ShouldStreamResponse() {
        when(getMovementUseCase.findByProductId("ACC-001")).thenReturn(Flowable.just(movement));
        when(movementRestMapper.toResponseDto(movement)).thenReturn(responseDto);

        TestSubscriber<MovementResponseDto> subscriber =
                controller.getMovementsByProductId("ACC-001").test();
        subscriber.assertValue(responseDto);
        subscriber.assertComplete();
    }

    @Test
    @DisplayName("Should stream latest movements by product id")
    void getLatestMovementsByProductId_ShouldStreamResponse() {
        when(getMovementUseCase.findLatestByProductId("ACC-001", 10)).thenReturn(Flowable.just(movement));
        when(movementRestMapper.toResponseDto(movement)).thenReturn(responseDto);

        TestSubscriber<MovementResponseDto> subscriber =
                controller.getLatestMovementsByProductId("ACC-001", 10).test();
        subscriber.assertValue(responseDto);
        subscriber.assertComplete();
    }

    @Test
    @DisplayName("Should stream all movements")
    void getAllMovements_ShouldStreamResponse() {
        when(getMovementUseCase.findAll()).thenReturn(Flowable.just(movement));
        when(movementRestMapper.toResponseDto(movement)).thenReturn(responseDto);

        TestSubscriber<MovementResponseDto> subscriber = controller.getAllMovements().test();
        subscriber.assertValue(responseDto);
        subscriber.assertComplete();
    }
}
