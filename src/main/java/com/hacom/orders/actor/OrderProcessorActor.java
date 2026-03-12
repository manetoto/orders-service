package com.hacom.orders.actor;

import java.util.List;

import com.hacom.orders.dto.OrderRequest;
import com.hacom.orders.service.OrderService;
import com.hacom.orders.smpp.SmppSmsClient;

import akka.actor.AbstractActor;
import akka.actor.ActorRef;
import akka.actor.Props;
import akka.actor.Status;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.actor
 * @class OrderProcessorActor
 */
public class OrderProcessorActor extends AbstractActor {

    private final OrderService orderService;
    private final SmppSmsClient smppSmsClient;

    public static Props props(OrderService orderService, SmppSmsClient smppSmsClient) {
        return Props.create(OrderProcessorActor.class, () -> new OrderProcessorActor(orderService, smppSmsClient));
    }

    public OrderProcessorActor(OrderService orderService, SmppSmsClient smppSmsClient) {
        this.orderService = orderService;
        this.smppSmsClient = smppSmsClient;
    }

    @Override
    public Receive createReceive() {
        return receiveBuilder()
            .match(CreateOrderCommand.class, this::handleCreateOrder)
            .build();
    }

    private void handleCreateOrder(CreateOrderCommand command) {
        ActorRef replyTo = sender();
        OrderRequest request = new OrderRequest(
            command.orderId(),
            command.customerId(),
            command.customerPhoneNumber(),
            "CREATED",
            command.items(),
            null
        );

        orderService.create(request).subscribe(
            response -> smppSmsClient
                .sendSms(command.customerPhoneNumber(),
                    "Your order " + command.orderId() + " has been processed")
                .thenReturn(response)
                .subscribe(
                    result -> replyTo.tell(result, self()),
                    error -> replyTo.tell(new Status.Failure(error), self())
                ),
            error -> replyTo.tell(new Status.Failure(error), self())
        );
    }

    public record CreateOrderCommand(
        String orderId,
        String customerId,
        String customerPhoneNumber,
        List<String> items
    ) {
    }
}
