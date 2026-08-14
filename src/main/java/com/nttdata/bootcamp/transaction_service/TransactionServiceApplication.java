package com.nttdata.bootcamp.transaction_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Reactive Transaction Movement Ledger Microservice entry point for the BCP Financial Core.
 * <p>
 * Records and queries monetary movements for bank products (accounts and credits).
 * </p>
 */
@SpringBootApplication
public class TransactionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TransactionServiceApplication.class, args);
    }
}
