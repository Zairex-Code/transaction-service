package com.nttdata.bootcamp.transaction_service.infrastructure.persistence.repository;

import com.nttdata.bootcamp.transaction_service.infrastructure.persistence.document.MovementDocument;
import io.reactivex.rxjava3.core.Flowable;
import org.springframework.data.repository.reactive.RxJava3CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Reactive Spring Data MongoDB repository interface for the 'movements' collection.
 * <p>
 * Technical & Business Rules:
 * - Inherits non-blocking reactive CRUD operations from {@link RxJava3CrudRepository}.
 * - Leverages Spring Data derived query methods to eliminate manual DB queries.
 * </p>
 */
@Repository
public interface RxMovementRepository extends RxJava3CrudRepository<MovementDocument, String> {

    /**
     * Streams all movement documents registered under a specific product identifier.
     *
     * @param productId Unique product database identifier.
     * @return A {@link Flowable} streaming all matching {@link MovementDocument} entities.
     */
    Flowable<MovementDocument> findByProductId(String productId);
}
