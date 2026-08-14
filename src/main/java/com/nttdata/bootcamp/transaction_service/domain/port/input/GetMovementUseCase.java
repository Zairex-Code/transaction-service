package com.nttdata.bootcamp.transaction_service.domain.port.input;

import com.nttdata.bootcamp.transaction_service.domain.model.Movement;
import io.reactivex.rxjava3.core.Flowable;

/**
 * Input Port interface defining read contracts for querying monetary movements.
 * <p>
 * Technical & Business Rules:
 * - Pure Java domain interface decoupled from WebFlux, Spring or persistence layers.
 * </p>
 */
public interface GetMovementUseCase {

    /**
     * Retrieves all movements belonging to a specific product.
     *
     * @param productId Unique product database identifier.
     * @return A Flowable streaming all Movement entities associated with the product.
     */
    Flowable<Movement> findByProductId(String productId);

    /**
     * Retrieves the latest N movements belonging to a specific product.
     *
     * @param productId Unique product database identifier.
     * @param limit     Maximum number of most recent movements to retrieve.
     * @return A Flowable streaming the most recent Movement entities.
     */
    Flowable<Movement> findLatestByProductId(String productId, int limit);

    /**
     * Streams all registered movements stored within the financial core.
     *
     * @return A Flowable streaming all Movement entities available in persistence core.
     */
    Flowable<Movement> findAll();
}
