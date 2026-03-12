package com.hacom.orders.dto;

import java.time.OffsetDateTime;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.dto
 * @class OrderCountResponse
 */
public record OrderCountResponse(
    OffsetDateTime from,
    OffsetDateTime to,
    long total
) {
}
