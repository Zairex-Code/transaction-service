package com.nttdata.bootcamp.transaction_service.infrastructure.entrypoints.rest.dto;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * Data Transfer Object representing a standardized RFC 7807 HTTP REST error response body.
 */
@Builder(toBuilder = true)
public record ErrorResponseDto(

        LocalDateTime timestamp,

        Integer status,

        String error,

        String message,

        String path,

        List<String> details
) {
}
