package com.nttdata.bootcamp.transaction_service.domain.model;

/**
 * Enumeration representing the bank product type that originated a movement.
 */
public enum ProductType {
    /**
     * Passive bank account.
     */
    ACCOUNT,

    /**
     * Active credit product (personal or business loan).
     */
    CREDIT,

    /**
     * Credit card product.
     */
    CREDIT_CARD
}
