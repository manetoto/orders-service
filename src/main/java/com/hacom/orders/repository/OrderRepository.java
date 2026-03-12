package com.hacom.orders.repository;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import com.hacom.orders.model.Order;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.repository
 * @class OrderRepository
 */
public interface OrderRepository extends ReactiveMongoRepository<Order, ObjectId> {

    Mono<Order> findByOrderId(String orderId);

    Flux<Order> findByCustomerId(String customerId);

    Mono<Long> countByTsBetween(java.time.OffsetDateTime from, java.time.OffsetDateTime to);
}
