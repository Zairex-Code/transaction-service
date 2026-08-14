package com.nttdata.bootcamp.transaction_service.infrastructure.entrypoints.rest.dto;

import com.nttdata.bootcamp.transaction_service.domain.model.MovementType;
import com.nttdata.bootcamp.transaction_service.domain.model.ProductType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Data Transfer Object representing the incoming HTTP payload for a movement recording.
 *
 * @param productId    Unique product database identifier that originated the movement.
 * @param productType  Bank product type (ACCOUNT, CREDIT, CREDIT_CARD).
 * @param movementType Type of movement (DEPOSIT, WITHDRAWAL, PAYMENT, CARD_CONSUMPTION, TRANSFER).
 * @param amount       Positive monetary amount of the movement.
 */
public record MovementRequestDto(

        @NotBlank(message = "Product ID is required and cannot be blank")
        String productId,

        @NotNull(message = "Product type is required")
        ProductType productType,

        @NotNull(message = "Movement type is required")
        MovementType movementType,

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be greater than zero")
        Double amount
) {
}
