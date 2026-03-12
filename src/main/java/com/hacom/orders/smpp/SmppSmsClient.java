package com.hacom.orders.smpp;

import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import org.springframework.stereotype.Component;

import com.cloudhopper.commons.charset.CharsetUtil;
import com.cloudhopper.smpp.SmppBindType;
import com.cloudhopper.smpp.SmppClient;
import com.cloudhopper.smpp.SmppSession;
import com.cloudhopper.smpp.SmppSessionConfiguration;
import com.cloudhopper.smpp.impl.DefaultSmppClient;
import com.cloudhopper.smpp.pdu.SubmitSm;
import com.cloudhopper.smpp.type.Address;
import com.hacom.orders.config.AppProperties;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.smpp
 * @class SmppSmsClient
 */
@Component
public class SmppSmsClient {

    private final AppProperties.Smpp properties;
    private SmppClient client;
    private SmppSession session;
    private ExecutorService executor;
    private ScheduledExecutorService monitorExecutor;

    public SmppSmsClient(AppProperties appProperties) {
        this.properties = appProperties.getSmpp();
    }

    @PostConstruct
    public void init() {
        if (!properties.isEnabled()) {
            return;
        }
        this.executor = Executors.newCachedThreadPool();
        this.monitorExecutor = Executors.newSingleThreadScheduledExecutor();
        this.client = new DefaultSmppClient(executor, 1, monitorExecutor);
        this.session = bind();
    }

    @PreDestroy
    public void shutdown() {
        if (session != null) {
            try {
                session.unbind(5000);
            } catch (Exception ignored) {
            }
            session.destroy();
        }
        if (client != null) {
            client.destroy();
        }
        if (executor != null) {
            executor.shutdown();
        }
        if (monitorExecutor != null) {
            monitorExecutor.shutdown();
            try {
                monitorExecutor.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public Mono<Void> sendSms(String destination, String text) {
        if (!properties.isEnabled()) {
            return Mono.empty();
        }
        return Mono.<Void>fromRunnable(() -> {
                try {
                    ensureSession();
                    SubmitSm submit = new SubmitSm();
                    submit.setSourceAddress(new Address(
                        properties.getSourceTon(),
                        properties.getSourceNpi(),
                        properties.getSourceAddress()
                    ));
                    submit.setDestAddress(new Address(
                        properties.getDestTon(),
                        properties.getDestNpi(),
                        destination
                    ));
                    byte[] textBytes = CharsetUtil.encode(text, CharsetUtil.CHARSET_GSM);
                    submit.setShortMessage(textBytes);
                    session.submit(submit, properties.getRequestTimeoutMillis());
                } catch (Exception ex) {
                    throw new IllegalStateException("Failed to send SMS via SMPP", ex);
                }
            })
            .subscribeOn(Schedulers.boundedElastic());
    }

    private synchronized void ensureSession() {
        if (session != null && session.isBound()) {
            return;
        }
        this.session = bind();
    }

    private SmppSession bind() {
        SmppSessionConfiguration config = new SmppSessionConfiguration();
        config.setType(SmppBindType.TRANSCEIVER);
        config.setHost(properties.getHost());
        config.setPort(properties.getPort());
        config.setSystemId(properties.getSystemId());
        config.setPassword(properties.getPassword());
        config.setSystemType(Objects.toString(properties.getSystemType(), ""));
        config.setBindTimeout(properties.getBindTimeoutMillis());
        try {
            return client.bind(config, null);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to bind SMPP session", ex);
        }
    }
}
