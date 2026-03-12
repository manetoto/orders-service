package com.hacom.orders.grpc;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.grpc.server.service.GrpcService;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.server.ResponseStatusException;

import com.hacom.orders.actor.OrderProcessorActor.CreateOrderCommand;
import com.hacom.orders.dto.OrderResponse;

import akka.actor.ActorRef;
import akka.pattern.Patterns;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.grpc
 * @class OrdersGrpcService
 */
@GrpcService
public class OrdersGrpcService extends OrdersServiceGrpc.OrdersServiceImplBase {

    private final ActorRef orderProcessorActor;

    public OrdersGrpcService(@Qualifier("orderProcessorActor") ActorRef orderProcessorActor) {
        this.orderProcessorActor = orderProcessorActor;
    }

    @Override
    public void createOrder(CreateOrderRequest request, StreamObserver<CreateOrderResponse> responseObserver) {
        List<String> items = request.getItemsList();
        if (isBlank(request.getOrderId())
            || isBlank(request.getCustomerId())
            || isBlank(request.getCustomerPhoneNumber())
            || items == null
            || items.isEmpty()) {
            responseObserver.onError(
                Status.INVALID_ARGUMENT.withDescription("Missing required fields").asRuntimeException()
            );
            return;
        }

        CreateOrderCommand command = new CreateOrderCommand(
            request.getOrderId(),
            request.getCustomerId(),
            request.getCustomerPhoneNumber(),
            items
        );

        CompletionStage<Object> stage = Patterns.ask(orderProcessorActor, command, Duration.ofSeconds(5));
        stage.thenApply(response -> (OrderResponse) response)
            .thenApply(response -> CreateOrderResponse.newBuilder()
                .setOrderId(response.orderId())
                .setStatus(response.status())
                .build())
            .whenComplete((response, error) -> {
                if (error != null) {
                    responseObserver.onError(toGrpcError(error));
                    return;
                }
                responseObserver.onNext(response);
                responseObserver.onCompleted();
            });
    }

    private RuntimeException toGrpcError(Throwable error) {
        if (error instanceof CompletionException ex && ex.getCause() != null) {
            return toGrpcError(ex.getCause());
        }
        if (error instanceof ResponseStatusException ex) {
            HttpStatusCode status = ex.getStatusCode();
            if (status.value() == 400) {
                return Status.INVALID_ARGUMENT.withDescription(ex.getReason()).asRuntimeException();
            }
            if (status.value() == 404) {
                return Status.NOT_FOUND.withDescription(ex.getReason()).asRuntimeException();
            }
            return Status.INTERNAL.withDescription(ex.getReason()).asRuntimeException();
        }
        return Status.INTERNAL.withDescription("Internal error").withCause(error).asRuntimeException();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
