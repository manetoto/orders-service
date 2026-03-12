package com.hacom.orders.config;

import org.springframework.boot.reactor.netty.NettyReactiveWebServerFactory;
import org.springframework.boot.web.server.reactive.ReactiveWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.reactive.config.PathMatchConfigurer;
import org.springframework.web.reactive.config.WebFluxConfigurer;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.config
 * @class WebfluxConfig
 */
@Configuration
public class WebfluxConfig implements WebFluxConfigurer {

    @Bean
    public ReactiveWebServerFactory reactiveWebServerFactory(AppProperties appProperties) {
        NettyReactiveWebServerFactory factory = new NettyReactiveWebServerFactory();
        factory.setPort(appProperties.getWebflux().getPort());
        return factory;
    }

    @Override
    public void configurePathMatching(PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/api/orders-service",
            HandlerTypePredicate.forAnnotation(RestController.class));
    }
}
