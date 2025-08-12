package com.example.orderms.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class DLQMetrics {
    private final Counter dlqCounter;

    public DLQMetrics(MeterRegistry registry) {
        this.dlqCounter = Counter.builder("order_ms_dlq_events_total")
                .description("Total DLQ events published")
                .register(registry);
    }

    public void increment() { dlqCounter.increment(); }
}
