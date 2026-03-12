package com.hacom.orders.dto;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.dto
 * @class ErrorResponse
 */
public record ErrorResponse(
    OffsetDateTime timestamp,
    int status,
    String error,
    String message,
    List<String> details
) {
}
