package com.nttdata.bootcamp.transaction_service.application.usecase;

import com.nttdata.bootcamp.transaction_service.domain.model.Movement;
import com.nttdata.bootcamp.transaction_service.domain.port.input.RecordMovementUseCase;
import com.nttdata.bootcamp.transaction_service.domain.port.output.MovementPersistencePort;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service implementation of the {@link RecordMovementUseCase} input port.
 * <p>
 * Technical & Business Rules:
 * - Validates the incoming movement prior to persistence.
 * - Delegates persistence to the {@link MovementPersistencePort}.
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecordMovementUseCaseImpl implements RecordMovementUseCase {

    private final MovementPersistencePort movementPersistencePort;

    /**
     * Records a new monetary movement for a bank product.
     *
     * @param movement Domain entity instance containing the movement parameters.
     * @return A Single emitting the newly persisted Movement domain entity.
     */
    @Override
    public Single<Movement> execute(Movement movement) {
        log.info("Recording movement for product ID: {}",
                movement == null ? "null" : movement.getProductId());

        if (movement == null) {
            return Single.error(new IllegalArgumentException("Movement payload cannot be null"));
        }
        if (movement.getProductId() == null || movement.getProductId().isBlank()) {
            return Single.error(new IllegalArgumentException(
                    "Product ID is required for movement recording"));
        }
        if (movement.getProductType() == null) {
            return Single.error(new IllegalArgumentException("Product type is required"));
        }
        if (movement.getMovementType() == null) {
            return Single.error(new IllegalArgumentException("Movement type is required"));
        }
        if (movement.getAmount() == null || movement.getAmount() <= 0) {
            return Single.error(new IllegalArgumentException(
                    "Movement amount must be greater than zero"));
        }

        return movementPersistencePort.save(movement)
                .doOnSuccess(saved -> log.info("Movement recorded successfully. ID: {}", saved.getId()))
                .doOnError(error -> log.error("Failed to record movement. Error: {}", error.getMessage()));
    }
}
