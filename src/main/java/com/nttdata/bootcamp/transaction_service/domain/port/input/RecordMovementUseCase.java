package com.nttdata.bootcamp.transaction_service.domain.port.input;

import com.nttdata.bootcamp.transaction_service.domain.model.Movement;
import io.reactivex.rxjava3.core.Single;

/**
 * Input Port interface defining the contract for recording monetary movements.
 * <p>
 * Technical & Business Rules:
 * - Pure Java domain interface decoupled from Framework, MongoDB or WebFlux controllers.
 * </p>
 */
public interface RecordMovementUseCase {

    /**
     * Records a new monetary movement for a bank product.
     *
     * @param movement Domain entity instance containing the movement parameters.
     * @return A Single emitting the newly persisted Movement domain entity.
     */
    Single<Movement> execute(Movement movement);
}
