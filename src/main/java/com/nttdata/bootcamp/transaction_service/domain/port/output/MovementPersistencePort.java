package com.nttdata.bootcamp.transaction_service.domain.port.output;

import com.nttdata.bootcamp.transaction_service.domain.model.Movement;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;

/**
 * Secondary Output Port interface defining reactive database persistence operations for movements.
 * <p>
 * Technical & Business Rules:
 * - Pure Java domain interface decoupled from Spring Data, MongoDB, or driver implementation details.
 * - Enforces reactive, non-blocking asynchronous interaction with the underlying data store.
 * </p>
 */
public interface MovementPersistencePort {

    /**
     * Persists a new movement in core storage.
     *
     * @param movement Domain entity instance containing attributes to save.
     * @return A Single emitting the saved Movement domain entity.
     */
    Single<Movement> save(Movement movement);

    /**
     * Retrieves all movements registered under a specific product identifier.
     *
     * @param productId Unique product database identifier.
     * @return A Flowable streaming all matching Movement entities.
     */
    Flowable<Movement> findByProductId(String productId);

    /**
     * Streams all registered movements stored in the core database.
     *
     * @return A Flowable streaming all Movement entities available in storage.
     */
    Flowable<Movement> findAll();
}
