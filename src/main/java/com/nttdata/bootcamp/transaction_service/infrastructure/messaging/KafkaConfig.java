package com.nttdata.bootcamp.transaction_service.infrastructure.messaging;

import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Enables Kafka listener processing for the transaction-service.
 */
@Configuration
@EnableKafka
public class KafkaConfig {
}
