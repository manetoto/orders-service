package com.hacom.orders.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.hacom.orders.actor.OrderProcessorActor;
import com.hacom.orders.service.OrderService;
import com.hacom.orders.smpp.SmppSmsClient;

import akka.actor.ActorRef;
import akka.actor.ActorSystem;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.config
 * @class AkkaConfig
 */
@Configuration
public class AkkaConfig {

    @Bean(destroyMethod = "terminate")
    public ActorSystem actorSystem() {
        return ActorSystem.create("orders-service");
    }

    @Bean
    public ActorRef orderProcessorActor(
        ActorSystem actorSystem,
        OrderService orderService,
        SmppSmsClient smppSmsClient
    ) {
        return actorSystem.actorOf(OrderProcessorActor.props(orderService, smppSmsClient), "orderProcessor");
    }
}
