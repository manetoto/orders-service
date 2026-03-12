package com.hacom.orders.service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import org.apache.logging.log4j.Logger;
import com.hacom.orders.model.Order;
import com.hacom.orders.repository.OrderRepository;
import com.hacom.orders.dto.mapper.OrderMapper;
import com.hacom.orders.dto.OrderCountResponse;
import com.hacom.orders.dto.OrderRequest;
import com.hacom.orders.dto.OrderRequestUpdate;
import com.hacom.orders.dto.OrderResponse;
import com.hacom.orders.dto.OrderStatusResponse;
import com.hacom.orders.logging.LogUtil;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.service
 * @class OrderService
 */
@Service
public class OrderService {

    private static final Logger log = LogUtil.logger(OrderService.class);

    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public Mono<OrderResponse> create(OrderRequest request) {
        Order order = OrderMapper.toEntity(request);
        order.setId(null);
        if (order.getTs() == null) {
            order.setTs(java.time.OffsetDateTime.now());
        }
        return repository.save(order)
            .doOnSuccess(saved -> LogUtil.repositorySuccess(log, "save", orderSummary(saved)))
            .doOnError(error -> LogUtil.repositoryError(log, "save", error))
            .map(OrderMapper::toResponse);
    }

    public Flux<OrderResponse> list(String customerId, String orderId) {
        LogUtil.serviceSuccess(log, "list.filters",
            "customerId=" + safe(customerId) + ", orderId=" + safe(orderId));
        if (StringUtils.hasText(orderId)) {
            return repository.findByOrderId(orderId)
                .flux()
                .map(OrderMapper::toResponse)
                .doOnNext(order -> LogUtil.repositorySuccess(log, "findByOrderId", orderSummary(order)))
                .doOnError(error -> LogUtil.repositoryError(log, "findByOrderId", error));
        }
        if (StringUtils.hasText(customerId)) {
            return repository.findByCustomerId(customerId)
                .map(OrderMapper::toResponse)
                .doOnNext(order -> LogUtil.repositorySuccess(log, "findByCustomerId", orderSummary(order)))
                .doOnError(error -> LogUtil.repositoryError(log, "findByCustomerId", error));
        }
        return repository.findAll()
            .map(OrderMapper::toResponse)
            .doOnNext(order -> LogUtil.repositorySuccess(log, "findAll", orderSummary(order)))
            .doOnError(error -> LogUtil.repositoryError(log, "findAll", error));
    }

    public Mono<OrderResponse> getById(String id) {
        return repository.findById(toObjectId(id))
            .switchIfEmpty(Mono.error(new ResponseStatusException(NOT_FOUND, "Order not found")))
            .map(OrderMapper::toResponse)
            .doOnSuccess(order -> LogUtil.repositorySuccess(log, "findById", orderSummary(order)))
            .doOnError(error -> LogUtil.repositoryError(log, "findById", error));
    }

    public Mono<OrderResponse> update(String id, OrderRequestUpdate update) {
        ObjectId objectId = toObjectId(id);
        return repository.findById(objectId)
            .switchIfEmpty(Mono.error(new ResponseStatusException(NOT_FOUND, "Order not found")))
            .flatMap(existing -> {
                Order before = copy(existing);
                OrderMapper.updateEntity(existing, update);
                return repository.save(existing)
                    .doOnSuccess(saved -> LogUtil.repositorySuccess(log, "save",
                        "updated " + orderSummary(saved) + " | diff: " + diff(before, saved)))
                    .doOnError(error -> LogUtil.repositoryError(log, "save", error));
            })
            .map(OrderMapper::toResponse);
    }

    public Mono<Void> delete(String id) {
        ObjectId objectId = toObjectId(id);
        return repository.findById(objectId)
            .switchIfEmpty(Mono.error(new ResponseStatusException(NOT_FOUND, "Order not found")))
            .flatMap(existing -> repository.deleteById(objectId)
                .doOnSuccess(v -> LogUtil.repositorySuccess(log, "deleteById", orderSummary(existing)))
                .doOnError(error -> LogUtil.repositoryError(log, "deleteById", error)));
    }

    public Mono<OrderStatusResponse> getStatusByOrderId(String orderId) {
        if (!StringUtils.hasText(orderId)) {
            return Mono.error(new ResponseStatusException(BAD_REQUEST, "orderId is required"));
        }
        return repository.findByOrderId(orderId)
            .switchIfEmpty(Mono.error(new ResponseStatusException(NOT_FOUND, "Order not found")))
            .doOnSuccess(order -> LogUtil.repositorySuccess(log, "findByOrderId", orderSummary(order)))
            .doOnError(error -> LogUtil.repositoryError(log, "findByOrderId", error))
            .map(order -> new OrderStatusResponse(order.getOrderId(), order.getStatus()));
    }

    public Mono<OrderCountResponse> countByDateRange(OffsetDateTime from, OffsetDateTime to) {
        if (from == null || to == null) {
            return Mono.error(new ResponseStatusException(BAD_REQUEST, "from and to are required"));
        }
        if (to.isBefore(from)) {
            return Mono.error(new ResponseStatusException(BAD_REQUEST, "to must be after from"));
        }
        return repository.countByTsBetween(from, to)
            .doOnSuccess(total -> LogUtil.repositorySuccess(log, "countByTsBetween",
                "from=" + from + ", to=" + to + ", total=" + total))
            .doOnError(error -> LogUtil.repositoryError(log, "countByTsBetween", error))
            .map(total -> new OrderCountResponse(from, to, total));
    }

    private ObjectId toObjectId(String id) {
        try {
            return new ObjectId(id);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(BAD_REQUEST, "Invalid id format");
        }
    }

    private static Order copy(Order source) {
        Order copy = new Order();
        copy.setId(source.getId());
        copy.setOrderId(source.getOrderId());
        copy.setCustomerId(source.getCustomerId());
        copy.setCustomerPhoneNumber(source.getCustomerPhoneNumber());
        copy.setStatus(source.getStatus());
        copy.setItems(source.getItems());
        copy.setTs(source.getTs());
        return copy;
    }

    private static String diff(Order before, Order after) {
        StringBuilder sb = new StringBuilder();
        appendDiff(sb, "orderId", before.getOrderId(), after.getOrderId());
        appendDiff(sb, "customerId", before.getCustomerId(), after.getCustomerId());
        appendDiff(sb, "customerPhoneNumber", before.getCustomerPhoneNumber(), after.getCustomerPhoneNumber());
        appendDiff(sb, "status", before.getStatus(), after.getStatus());
        appendDiff(sb, "items", before.getItems(), after.getItems());
        appendDiff(sb, "ts", before.getTs(), after.getTs());
        if (sb.length() == 0) {
            return "no changes";
        }
        return sb.toString();
    }

    private static void appendDiff(StringBuilder sb, String field, Object before, Object after) {
        if (Objects.equals(before, after)) {
            return;
        }
        if (sb.length() > 0) {
            sb.append("; ");
        }
        sb.append(field)
            .append(": '")
            .append(String.valueOf(before))
            .append("' -> '")
            .append(String.valueOf(after))
            .append("'");
    }

    private static String orderSummary(Order order) {
        return "id=" + idToString(order.getId())
            + ", orderId=" + safe(order.getOrderId())
            + ", customerId=" + safe(order.getCustomerId())
            + ", customerPhoneNumber=" + safe(order.getCustomerPhoneNumber())
            + ", status=" + safe(order.getStatus())
            + ", items=" + listToString(order.getItems())
            + ", ts=" + timeToString(order.getTs());
    }

    private static String orderSummary(OrderResponse order) {
        return "id=" + safe(order.id())
            + ", orderId=" + safe(order.orderId())
            + ", customerId=" + safe(order.customerId())
            + ", customerPhoneNumber=" + safe(order.customerPhoneNumber())
            + ", status=" + safe(order.status())
            + ", items=" + listToString(order.items())
            + ", ts=" + timeToString(order.ts());
    }

    private static String idToString(ObjectId id) {
        return id == null ? "null" : id.toHexString();
    }

    private static String timeToString(OffsetDateTime ts) {
        return ts == null ? "null" : ts.toString();
    }

    private static String listToString(List<String> items) {
        return items == null ? "null" : items.toString();
    }

    private static String safe(String value) {
        return StringUtils.hasText(value) ? value : "null";
    }
}
