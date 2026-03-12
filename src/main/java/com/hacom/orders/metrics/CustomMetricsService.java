package com.hacom.orders.metrics;

import org.springframework.stereotype.Service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.metrics
 * @class CustomMetricsService
 */
@Service
public class CustomMetricsService {

    private final Counter createCounter;
    private final Counter listCounter;
    private final Counter getByIdCounter;
    private final Counter statusCounter;
    private final Counter countCounter;
    private final Counter updateCounter;
    private final Counter deleteCounter;

    public CustomMetricsService(MeterRegistry meterRegistry) {
        this.createCounter = meterRegistry.counter("orders.controller.requests", "endpoint", "create");
        this.listCounter = meterRegistry.counter("orders.controller.requests", "endpoint", "list");
        this.getByIdCounter = meterRegistry.counter("orders.controller.requests", "endpoint", "getById");
        this.statusCounter = meterRegistry.counter("orders.controller.requests", "endpoint", "getStatus");
        this.countCounter = meterRegistry.counter("orders.controller.requests", "endpoint", "countByDateRange");
        this.updateCounter = meterRegistry.counter("orders.controller.requests", "endpoint", "update");
        this.deleteCounter = meterRegistry.counter("orders.controller.requests", "endpoint", "delete");
    }

    public void incrementCreate() {
        createCounter.increment();
    }

    public void incrementList() {
        listCounter.increment();
    }

    public void incrementGetById() {
        getByIdCounter.increment();
    }

    public void incrementGetStatus() {
        statusCounter.increment();
    }

    public void incrementCountByDateRange() {
        countCounter.increment();
    }

    public void incrementUpdate() {
        updateCounter.increment();
    }

    public void incrementDelete() {
        deleteCounter.increment();
    }
}
