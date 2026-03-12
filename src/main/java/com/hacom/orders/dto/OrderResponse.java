package com.hacom.orders.dto;

import java.time.OffsetDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.dto
 * @class OrderResponse
 */
public record OrderResponse(
    @JsonProperty("_id") String id,
    String orderId,
    String customerId,
    String customerPhoneNumber,
    String status,
    List<String> items,
    OffsetDateTime ts
) {
}
