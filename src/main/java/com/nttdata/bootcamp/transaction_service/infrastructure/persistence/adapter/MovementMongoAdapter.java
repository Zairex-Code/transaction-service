package com.nttdata.bootcamp.transaction_service.infrastructure.persistence.adapter;

import com.nttdata.bootcamp.transaction_service.domain.model.Movement;
import com.nttdata.bootcamp.transaction_service.domain.port.output.MovementPersistencePort;
import com.nttdata.bootcamp.transaction_service.infrastructure.persistence.mapper.MovementPersistenceMapper;
import com.nttdata.bootcamp.transaction_service.infrastructure.persistence.repository.RxMovementRepository;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Persistence adapter implementation for {@link MovementPersistencePort} interfacing with MongoDB.
 * <p>
 * Technical & Business Rules:
 * - Implements Hexagonal Architecture secondary output port for movement storage.
 * - Uses {@link MovementPersistenceMapper} to convert between domain entities and MongoDB documents.
 * </p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MovementMongoAdapter implements MovementPersistencePort {

    private final RxMovementRepository repository;
    private final MovementPersistenceMapper mapper;

    /**
     * Persists a movement entity in MongoDB storage.
     *
     * @param movement Domain model instance containing state to persist.
     * @return A {@link Single} emitting the saved {@link Movement} domain entity.
     */
    @Override
    public Single<Movement> save(Movement movement) {
        log.debug("Adapting domain Movement to Document for persistence. Product ID: {}",
                movement.getProductId());
        return Single.just(movement)
                .map(mapper::toDocument)
                .flatMap(repository::save)
                .map(mapper::toDomain)
                .doOnSuccess(saved -> log.debug("Successfully saved movement ID: {}", saved.getId()));
    }

    /**
     * Retrieves all movement entities associated with a specific product identifier.
     *
     * @param productId Unique product database identifier.
     * @return A {@link Flowable} streaming matching {@link Movement} domain entities.
     */
    @Override
    public Flowable<Movement> findByProductId(String productId) {
        log.debug("Streaming movement documents from MongoDB for product ID: {}", productId);
        return repository.findByProductId(productId)
                .map(mapper::toDomain);
    }

    /**
     * Streams all registered movement entities stored in MongoDB.
     *
     * @return A {@link Flowable} streaming all available {@link Movement} domain entities.
     */
    @Override
    public Flowable<Movement> findAll() {
        log.debug("Streaming all movement documents from MongoDB collection");
        return repository.findAll()
                .map(mapper::toDomain);
    }
}
