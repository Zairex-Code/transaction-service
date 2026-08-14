package com.nttdata.bootcamp.transaction_service.infrastructure.persistence.mapper;

import com.nttdata.bootcamp.transaction_service.domain.model.Movement;
import com.nttdata.bootcamp.transaction_service.infrastructure.persistence.document.MovementDocument;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper interface for converting between pure domain {@link Movement} entities
 * and MongoDB {@link MovementDocument} documents.
 */
@Mapper(componentModel = "spring")
public interface MovementPersistenceMapper {

    /**
     * Converts a pure domain {@link Movement} entity into a MongoDB {@link MovementDocument}.
     *
     * @param movement Domain model instance.
     * @return Converted {@link MovementDocument} for NoSQL persistence.
     */
    MovementDocument toDocument(Movement movement);

    /**
     * Converts a MongoDB {@link MovementDocument} into a pure domain {@link Movement} entity.
     *
     * @param document MongoDB document retrieved from storage.
     * @return Converted immutable {@link Movement} domain entity.
     */
    Movement toDomain(MovementDocument document);
}
