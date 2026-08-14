package com.nttdata.bootcamp.transaction_service.infrastructure.entrypoints.rest.mapper;

import com.nttdata.bootcamp.transaction_service.domain.model.Movement;
import com.nttdata.bootcamp.transaction_service.infrastructure.entrypoints.rest.dto.MovementRequestDto;
import com.nttdata.bootcamp.transaction_service.infrastructure.entrypoints.rest.dto.MovementResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper interface for converting between REST HTTP DTOs and pure domain {@link Movement} entities.
 */
@Mapper(componentModel = "spring")
public interface MovementRestMapper {

    /**
     * Converts an incoming {@link MovementRequestDto} payload into a pure domain {@link Movement} entity.
     * <p>
     * The system-generated id and audit timestamp are ignored during request mapping.
     * </p>
     *
     * @param dto Incoming HTTP request body payload.
     * @return Converted immutable {@link Movement} domain model.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Movement toDomain(MovementRequestDto dto);

    /**
     * Converts a pure domain {@link Movement} entity into an outbound {@link MovementResponseDto}.
     *
     * @param movement Core domain movement instance.
     * @return Converted {@link MovementResponseDto} for REST HTTP response body.
     */
    MovementResponseDto toResponseDto(Movement movement);
}
