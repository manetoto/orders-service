package com.hacom.orders.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.OffsetDateTime;

import com.hacom.orders.service.OrderService;
import com.hacom.orders.dto.OrderCountResponse;
import com.hacom.orders.dto.OrderRequest;
import com.hacom.orders.dto.OrderRequestUpdate;
import com.hacom.orders.dto.OrderResponse;
import com.hacom.orders.dto.OrderStatusResponse;
import com.hacom.orders.logging.LogUtil;
import com.hacom.orders.metrics.CustomMetricsService;

import jakarta.validation.Valid;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.apache.logging.log4j.Logger;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.controller
 * @class OrderController
 */
@RestController
@RequestMapping("/orders")
@Tag(name = "Orders", description = "Endpoints for order management")
public class OrderController {

    private static final Logger log = LogUtil.logger(OrderController.class);
    private final OrderService service;
    private final CustomMetricsService metrics;

    public OrderController(OrderService service, CustomMetricsService metrics) {
        this.service = service;
        this.metrics = metrics;
    }

    @Operation(summary = "Create order", description = "Create an order in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Order created",
            content = @Content(schema = @Schema(implementation = OrderResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(schema = @Schema(implementation = com.hacom.orders.dto.ErrorResponse.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<OrderResponse> create(@Valid @RequestBody OrderRequest order) {
        metrics.incrementCreate();
        LogUtil.controllerRequest(log, "create", order);
        return service.create(order)
            .doOnSuccess(response -> LogUtil.controllerResponse(log, "create", response))
            .doOnError(error -> LogUtil.controllerError(log, "create", error));
    }

    @Operation(summary = "Show Orders", description = "Order list with optional filters")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Order List",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = OrderResponse.class))))
    })
    @GetMapping
    public Flux<OrderResponse> list(
        @Parameter(description = "Filter by customerId", required = false)
        @RequestParam(value = "customerId", required = false) String customerId,
        @Parameter(description = "Filter by orderId", required = false)
        @RequestParam(value = "orderId", required = false) String orderId
    ) {
        metrics.incrementList();
        LogUtil.controllerRequest(log, "list", "customerId=" + customerId + ", orderId=" + orderId);
        return service.list(customerId, orderId)
            .doOnNext(response -> LogUtil.controllerResponse(log, "list", response))
            .doOnError(error -> LogUtil.controllerError(log, "list", error));
    }

    @Operation(summary = "Get order", description = "Get an order by your Mongo ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Order found",
            content = @Content(schema = @Schema(implementation = OrderResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid Id",
            content = @Content(schema = @Schema(implementation = com.hacom.orders.dto.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Order not found",
            content = @Content(schema = @Schema(implementation = com.hacom.orders.dto.ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public Mono<OrderResponse> getById(@PathVariable String id) {
        metrics.incrementGetById();
        LogUtil.controllerRequest(log, "getById", "id=" + id);
        return service.getById(id)
            .doOnSuccess(response -> LogUtil.controllerResponse(log, "getById", response))
            .doOnError(error -> LogUtil.controllerError(log, "getById", error));
    }

    @Operation(summary = "Get state order", description = "Consulta el estado por orderId")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "State order",
            content = @Content(schema = @Schema(implementation = OrderStatusResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(schema = @Schema(implementation = com.hacom.orders.dto.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "order not found",
            content = @Content(schema = @Schema(implementation = com.hacom.orders.dto.ErrorResponse.class)))
    })
    @GetMapping("/status")
    public Mono<OrderStatusResponse> getStatus(@RequestParam("orderId") String orderId) {
        metrics.incrementGetStatus();
        LogUtil.controllerRequest(log, "getStatus", "orderId=" + orderId);
        return service.getStatusByOrderId(orderId)
            .doOnSuccess(response -> LogUtil.controllerResponse(log, "getStatus", response))
            .doOnError(error -> LogUtil.controllerError(log, "getStatus", error));
    }

    @Operation(summary = "Count orders", description = "Count orders by date range")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Order Count",
            content = @Content(schema = @Schema(implementation = OrderCountResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(schema = @Schema(implementation = com.hacom.orders.dto.ErrorResponse.class)))
    })
    @GetMapping("/count")
    public Mono<OrderCountResponse> countByDateRange(
        @Parameter(description = "Start date (OffsetDateTime)", required = true)
        @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
        @Parameter(description = "End date (OffsetDateTime)", required = true)
        @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to
    ) {
        metrics.incrementCountByDateRange();
        LogUtil.controllerRequest(log, "countByDateRange", "from=" + from + ", to=" + to);
        return service.countByDateRange(from, to)
            .doOnSuccess(response -> LogUtil.controllerResponse(log, "countByDateRange", response))
            .doOnError(error -> LogUtil.controllerError(log, "countByDateRange", error));
    }

    @Operation(summary = "Update order", description = "Update an order by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Updated order",
            content = @Content(schema = @Schema(implementation = OrderResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(schema = @Schema(implementation = com.hacom.orders.dto.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Order not found",
            content = @Content(schema = @Schema(implementation = com.hacom.orders.dto.ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public Mono<OrderResponse> update(@PathVariable String id, @RequestBody OrderRequestUpdate order) {
        metrics.incrementUpdate();
        LogUtil.controllerRequest(log, "update", "id=" + id + ", body=" + order);
        return service.update(id, order)
            .doOnSuccess(response -> LogUtil.controllerResponse(log, "update", response))
            .doOnError(error -> LogUtil.controllerError(log, "update", error));
    }

    @Operation(summary = "Delete order", description = "Delete an order by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Deleted order"),
        @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(schema = @Schema(implementation = com.hacom.orders.dto.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Order not found",
            content = @Content(schema = @Schema(implementation = com.hacom.orders.dto.ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(@PathVariable String id) {
        metrics.incrementDelete();
        LogUtil.controllerRequest(log, "delete", "id=" + id);
        return service.delete(id)
            .doOnSuccess(response -> LogUtil.controllerResponse(log, "delete", response))
            .doOnError(error -> LogUtil.controllerError(log, "delete", error));
    }
}
