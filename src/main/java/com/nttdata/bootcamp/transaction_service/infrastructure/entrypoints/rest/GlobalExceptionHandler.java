package com.nttdata.bootcamp.transaction_service.infrastructure.entrypoints.rest;

import com.nttdata.bootcamp.transaction_service.infrastructure.entrypoints.rest.dto.ErrorResponseDto;
import io.reactivex.rxjava3.core.Single;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;

/**
 * Global reactive exception handler providing centralized RFC 7807 error responses for the REST API.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles illegal argument exceptions thrown by domain use cases or validation logic.
     *
     * @param ex       Captured {@link IllegalArgumentException}.
     * @param exchange Current reactive HTTP exchange context.
     * @return A {@link Single} emitting a {@link ResponseEntity} with HTTP 400 Bad Request status.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Single<ResponseEntity<ErrorResponseDto>> handleIllegalArgumentException(
            IllegalArgumentException ex, ServerWebExchange exchange) {
        log.warn("Business validation rule violated: {}", ex.getMessage());

        return Single.just(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), exchange)));
    }

    /**
     * Handles WebFlux DTO validation errors triggered by Jakarta @Valid on REST endpoints.
     *
     * @param ex       Captured {@link WebExchangeBindException}.
     * @param exchange Current reactive HTTP exchange context.
     * @return A {@link Single} emitting a {@link ResponseEntity} with HTTP 400 Bad Request status.
     */
    @ExceptionHandler(WebExchangeBindException.class)
    public Single<ResponseEntity<ErrorResponseDto>> handleWebExchangeBindException(
            WebExchangeBindException ex, ServerWebExchange exchange) {
        log.warn("DTO request validation failed for path: {}",
                exchange.getRequest().getPath().value());

        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .toList();

        ErrorResponseDto errorResponse = buildErrorResponse(
                HttpStatus.BAD_REQUEST, "Request payload validation failed", exchange)
                .toBuilder()
                .details(details)
                .build();

        return Single.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse));
    }

    /**
     * Fallback handler for all unexpected or unhandled system exceptions.
     *
     * @param ex       Captured generic {@link Exception}.
     * @param exchange Current reactive HTTP exchange context.
     * @return A {@link Single} emitting a {@link ResponseEntity} with HTTP 500 Internal Server Error status.
     */
    @ExceptionHandler(Exception.class)
    public Single<ResponseEntity<ErrorResponseDto>> handleGenericException(
            Exception ex, ServerWebExchange exchange) {
        log.error("Unhandled internal server exception encountered", ex);

        return Single.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                        "An unexpected internal server error occurred. "
                                + "Please contact system support.", exchange)));
    }

    /**
     * Builds a standardized RFC 7807 {@link ErrorResponseDto}.
     *
     * @param status   HTTP status used for the error response.
     * @param message  Human-readable error message.
     * @param exchange Current reactive HTTP exchange context.
     * @return A fully populated immutable {@link ErrorResponseDto}.
     */
    private ErrorResponseDto buildErrorResponse(HttpStatus status, String message,
                                                ServerWebExchange exchange) {
        return ErrorResponseDto.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(exchange.getRequest().getPath().value())
                .build();
    }
}
