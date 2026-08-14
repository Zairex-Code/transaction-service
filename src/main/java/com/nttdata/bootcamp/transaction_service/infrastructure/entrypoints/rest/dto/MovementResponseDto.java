package com.nttdata.bootcamp.transaction_service.infrastructure.entrypoints.rest.dto;

import com.nttdata.bootcamp.transaction_service.domain.model.MovementType;
import com.nttdata.bootcamp.transaction_service.domain.model.ProductType;
import java.time.LocalDateTime;
import lombok.Builder;

/**
 * Data Transfer Object representing the outbound HTTP REST response payload for a movement.
 */
@Builder
public record MovementResponseDto(

        String id,

        String productId,

        ProductType productType,

        MovementType movementType,

        Double amount,

        LocalDateTime createdAt
) {
}
