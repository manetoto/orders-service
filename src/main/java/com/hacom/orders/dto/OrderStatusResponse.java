package com.hacom.orders.dto;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.dto
 * @class OrderStatusResponse
 */
public record OrderStatusResponse(
    String orderId,
    String status
) {
}
