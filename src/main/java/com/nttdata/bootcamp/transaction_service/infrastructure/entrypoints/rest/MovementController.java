package com.nttdata.bootcamp.transaction_service.infrastructure.entrypoints.rest;

import com.nttdata.bootcamp.transaction_service.domain.port.input.GetMovementUseCase;
import com.nttdata.bootcamp.transaction_service.domain.port.input.RecordMovementUseCase;
import com.nttdata.bootcamp.transaction_service.infrastructure.entrypoints.rest.dto.MovementRequestDto;
import com.nttdata.bootcamp.transaction_service.infrastructure.entrypoints.rest.dto.MovementResponseDto;
import com.nttdata.bootcamp.transaction_service.infrastructure.entrypoints.rest.mapper.MovementRestMapper;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reactive REST Controller exposing HTTP endpoints for monetary movement management.
 * <p>
 * Technical & Business Rules:
 * - Implements Non-Blocking I/O REST API endpoints powered by Spring WebFlux and Netty.
 * - Delegates business orchestration strictly to input ports (Use Cases).
 * - Non-blocking execution using RxJava 3 (Single / Flowable).
 * </p>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/movements")
@RequiredArgsConstructor
public class MovementController {

    private final RecordMovementUseCase recordMovementUseCase;
    private final GetMovementUseCase getMovementUseCase;
    private final MovementRestMapper movementRestMapper;

    /**
     * Records a new monetary movement in the ledger.
     *
     * @param requestDto Validated request payload containing the movement details.
     * @return A {@link Single} emitting the created {@link MovementResponseDto} with HTTP 201 status.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Single<MovementResponseDto> recordMovement(@Valid @RequestBody MovementRequestDto requestDto) {
        log.info("REST request received to record movement for product ID: {}", requestDto.productId());
        return Single.just(requestDto)
                .map(movementRestMapper::toDomain)
                .map(movement -> movement.toBuilder().createdAt(LocalDateTime.now()).build())
                .flatMap(recordMovementUseCase::execute)
                .map(movementRestMapper::toResponseDto)
                .doOnSuccess(response -> log.info("Movement successfully recorded via REST. ID: {}", response.id()));
    }

    /**
     * Streams all movements associated with a specific product.
     *
     * @param productId Unique product database identifier.
     * @return A {@link Flowable} streaming matching {@link MovementResponseDto} entities.
     */
    @GetMapping("/product/{productId}")
    @ResponseStatus(HttpStatus.OK)
    public Flowable<MovementResponseDto> getMovementsByProductId(@PathVariable String productId) {
        log.debug("REST request received to fetch movements for product ID: {}", productId);
        return getMovementUseCase.findByProductId(productId)
                .map(movementRestMapper::toResponseDto);
    }

    /**
     * Streams the latest N movements associated with a specific product.
     *
     * @param productId Unique product database identifier.
     * @param limit     Maximum number of most recent movements to retrieve.
     * @return A {@link Flowable} streaming the most recent {@link MovementResponseDto} entities.
     */
    @GetMapping("/product/{productId}/latest/{limit}")
    @ResponseStatus(HttpStatus.OK)
    public Flowable<MovementResponseDto> getLatestMovementsByProductId(
            @PathVariable String productId, @PathVariable int limit) {
        log.debug("REST request received to fetch latest {} movements for product ID: {}", limit, productId);
        return getMovementUseCase.findLatestByProductId(productId, limit)
                .map(movementRestMapper::toResponseDto);
    }

    /**
     * Streams all registered movements in the core system.
     *
     * @return A {@link Flowable} streaming all {@link MovementResponseDto} entities.
     */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Flowable<MovementResponseDto> getAllMovements() {
        log.debug("REST request received to fetch all movements");
        return getMovementUseCase.findAll()
                .map(movementRestMapper::toResponseDto);
    }
}
