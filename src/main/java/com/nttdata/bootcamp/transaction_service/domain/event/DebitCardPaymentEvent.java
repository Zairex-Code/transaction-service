package com.nttdata.bootcamp.transaction_service.domain.event;

/**
 * Snapshot of the debit card payment domain event consumed from Kafka.
 *
 * @param accountId Unique identifier of the debited account.
 * @param cardId    Unique identifier of the debit card used.
 * @param amount    Monetary amount of the payment.
 * @param timestamp Epoch milliseconds when the event occurred.
 */
public record DebitCardPaymentEvent(
        String accountId,
        String cardId,
        Double amount,
        long timestamp
) {
}
