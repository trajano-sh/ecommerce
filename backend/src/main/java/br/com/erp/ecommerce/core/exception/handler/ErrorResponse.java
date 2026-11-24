package br.com.erp.ecommerce.core.exception.handler;

import java.time.Instant;

public record ErrorResponse(
        int status,
        String message,
        Instant timestamp
) {
}
