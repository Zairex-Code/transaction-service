package com.nttdata.bootcamp.transaction_service.application.usecase;

import com.nttdata.bootcamp.transaction_service.domain.model.Movement;
import com.nttdata.bootcamp.transaction_service.domain.port.input.GetMovementUseCase;
import com.nttdata.bootcamp.transaction_service.domain.port.output.MovementPersistencePort;
import io.reactivex.rxjava3.core.Flowable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service implementation of the {@link GetMovementUseCase} input port.
 * <p>
 * Technical & Business Rules:
 * - Delegates reactive query operations to the output persistence port.
 * - Emits log traces for non-blocking audit tracking during read operations.
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetMovementUseCaseImpl implements GetMovementUseCase {

    private final MovementPersistencePort movementPersistencePort;

    /**
     * Retrieves all movements belonging to a specific product.
     *
     * @param productId Unique product database identifier.
     * @return A Flowable streaming all Movement entities associated with the product.
     */
    @Override
    public Flowable<Movement> findByProductId(String productId) {
        log.debug("Streaming movements for product ID: {}", productId);
        return movementPersistencePort.findByProductId(productId);
    }

    /**
     * Retrieves the latest N movements belonging to a specific product.
     *
     * @param productId Unique product database identifier.
     * @param limit     Maximum number of most recent movements to retrieve.
     * @return A Flowable streaming the most recent Movement entities.
     */
    @Override
    public Flowable<Movement> findLatestByProductId(String productId, int limit) {
        log.debug("Streaming latest {} movements for product ID: {}", limit, productId);
        return movementPersistencePort.findByProductId(productId)
                .sorted((m1, m2) -> m2.getCreatedAt().compareTo(m1.getCreatedAt()))
                .take(limit);
    }

    /**
     * Streams all registered movements stored within the financial core.
     *
     * @return A Flowable streaming all Movement entities available in persistence core.
     */
    @Override
    public Flowable<Movement> findAll() {
        log.debug("Streaming all movements stored in financial core");
        return movementPersistencePort.findAll();
    }
}
