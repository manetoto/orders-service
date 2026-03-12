package com.hacom.orders.dto;

import java.time.OffsetDateTime;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.dto
 * @class OrderRequest
 */
public record OrderRequest(
    @NotBlank String orderId,
    @NotBlank String customerId,
    @NotBlank String customerPhoneNumber,
    @NotBlank String status,
    @NotEmpty List<String> items,
    OffsetDateTime ts
) {
}
