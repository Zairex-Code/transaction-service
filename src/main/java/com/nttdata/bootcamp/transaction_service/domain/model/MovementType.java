package com.nttdata.bootcamp.transaction_service.domain.model;

/**
 * Enumeration representing the type of monetary movement recorded for a bank product.
 */
public enum MovementType {
    /**
     * Monetary deposit into an account.
     */
    DEPOSIT,

    /**
     * Monetary withdrawal from an account.
     */
    WITHDRAWAL,

    /**
     * Payment towards a credit product.
     */
    PAYMENT,

    /**
     * Consumption charged to a credit card.
     */
    CARD_CONSUMPTION,

    /**
     * Transfer between accounts.
     */
    TRANSFER
}
