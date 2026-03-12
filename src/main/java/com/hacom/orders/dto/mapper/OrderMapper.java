package com.hacom.orders.dto.mapper;

import java.time.OffsetDateTime;

import com.hacom.orders.model.Order;
import com.hacom.orders.dto.OrderRequest;
import com.hacom.orders.dto.OrderRequestUpdate;
import com.hacom.orders.dto.OrderResponse;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.dto.mapper
 * @class OrderMapper
 */
public final class OrderMapper {

    private OrderMapper() {
    }

    public static Order toEntity(OrderRequest request) {
        Order order = new Order();
        order.setOrderId(request.orderId());
        order.setCustomerId(request.customerId());
        order.setCustomerPhoneNumber(request.customerPhoneNumber());
        order.setStatus(request.status());
        order.setItems(request.items());
        order.setTs(request.ts());
        return order;
    }

    public static void updateEntity(Order existing, OrderRequest request) {
        existing.setOrderId(request.orderId());
        existing.setCustomerId(request.customerId());
        existing.setCustomerPhoneNumber(request.customerPhoneNumber());
        existing.setStatus(request.status());
        existing.setItems(request.items());
        existing.setTs(request.ts());
    }

    public static void updateEntity(Order existing, OrderRequestUpdate request) {
        if (request.orderId() != null) {
            existing.setOrderId(request.orderId());
        }
        if (request.customerId() != null) {
            existing.setCustomerId(request.customerId());
        }
        if (request.customerPhoneNumber() != null) {
            existing.setCustomerPhoneNumber(request.customerPhoneNumber());
        }
        if (request.status() != null) {
            existing.setStatus(request.status());
        }
        if (request.items() != null) {
            existing.setItems(request.items());
        }
        if (request.ts() != null) {
            existing.setTs(request.ts());
        }
    }

    public static OrderResponse toResponse(Order order) {
        String id = order.getId() == null ? null : order.getId().toHexString();
        OffsetDateTime ts = order.getTs();
        return new OrderResponse(
            id,
            order.getOrderId(),
            order.getCustomerId(),
            order.getCustomerPhoneNumber(),
            order.getStatus(),
            order.getItems(),
            ts
        );
    }
}
