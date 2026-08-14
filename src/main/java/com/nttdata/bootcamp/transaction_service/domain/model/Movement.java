package com.nttdata.bootcamp.transaction_service.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Pure Java Domain representing a monetary movement (ledger entry) for a bank product.
 * <p>
 * Technical & Business Rules:
 * - Pure POJO decoupled from Spring Framework, MongoDB, or transport layers.
 * - Immutable state management using Lombok Builder.
 * - Represents an append-only record of a financial transaction.
 * </p>
 */
@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Movement {

    private final String id;
    private final String productId;
    private final ProductType productType;
    private final MovementType movementType;
    private final Double amount;
    private final LocalDateTime createdAt;

    /**
     * Factory method creating a new immutable movement with the current audit timestamp.
     *
     * @param productId    Unique identifier of the product that originated the movement.
     * @param productType  Bank product type (ACCOUNT, CREDIT, CREDIT_CARD).
     * @param movementType Type of movement (DEPOSIT, WITHDRAWAL, PAYMENT, CARD_CONSUMPTION, TRANSFER).
     * @param amount       Monetary amount of the movement.
     * @return A new immutable Movement instance.
     */
    public static Movement recorded(String productId, ProductType productType,
                                    MovementType movementType, Double amount) {
        return Movement.builder()
                .productId(Objects.requireNonNull(productId, "productId must not be null"))
                .productType(Objects.requireNonNull(productType, "productType must not be null"))
                .movementType(Objects.requireNonNull(movementType, "movementType must not be null"))
                .amount(Objects.requireNonNull(amount, "amount must not be null"))
                .createdAt(LocalDateTime.now())
                .build();
    }
}
